import fs from "fs";
import path from "path";

const outDir = process.argv[2] || ".";
const outFile = path.join(outDir, "network_capture2.jsonl");
const wsFile = path.join(outDir, "ws_capture.jsonl");
const summaryFile = path.join(outDir, "endpoints_summary2.json");
const port = process.argv[3] || "9222";

const requests = new Map();
const wsMeta = new Map();
const summary = [];

function jlog(file, obj) {
  fs.appendFileSync(file, JSON.stringify(obj) + "\n");
}
function log(obj) { jlog(outFile, obj); }
function logWs(obj) { jlog(wsFile, obj); }

async function getWsUrl() {
  const res = await fetch(`http://127.0.0.1:${port}/json/version`);
  const j = await res.json();
  return j.webSocketDebuggerUrl;
}

function connect(wsUrl) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(wsUrl);
    ws.onopen = () => resolve(ws);
    ws.onerror = (e) => reject(e);
  });
}

let id = 0;
function send(ws, method, params = {}, sessionId) {
  const msg = { id: ++id, method, params };
  if (sessionId) msg.sessionId = sessionId;
  ws.send(JSON.stringify(msg));
  return msg.id;
}

const pending = new Map();
function sendAndWait(ws, method, params = {}, sessionId) {
  return new Promise((resolve) => {
    const msgId = send(ws, method, params, sessionId);
    pending.set(msgId, { resolve, method });
    setTimeout(() => {
      if (pending.has(msgId)) { pending.delete(msgId); resolve({ timeout: true, method }); }
    }, 15000);
  });
}

async function enableForSession(ws, sessionId, label) {
  try {
    await sendAndWait(ws, "Network.enable", { maxTotalBufferSize: 20000000, maxResourceBufferSize: 10000000, maxPostDataSize: 65536 }, sessionId);
    send(ws, "Runtime.enable", {}, sessionId);
    send(ws, "Page.enable", {}, sessionId);
    console.log("enabled network for", label, "session", sessionId);
  } catch (e) {
    console.log("enable error", label, e?.message || e);
  }
}

async function main() {
  fs.mkdirSync(outDir, { recursive: true });
  fs.writeFileSync(outFile, "");
  fs.writeFileSync(wsFile, "");
  fs.writeFileSync(summaryFile, "[]");
  const wsUrl = await getWsUrl();
  console.log("WS:", wsUrl);
  const ws = await connect(wsUrl);
  console.log("connected");

  ws.onmessage = async (ev) => {
    let msg;
    try { msg = JSON.parse(ev.data); } catch { return; }
    if (msg.id && pending.has(msg.id)) {
      const p = pending.get(msg.id);
      pending.delete(msg.id);
      if (msg.error) p.resolve({ error: msg.error });
      else p.resolve(msg.result || {});
      return;
    }
    const { method, params, sessionId } = msg;
    if (!method) return;

    if (method === "Target.attachedToTarget") {
      const info = params?.targetInfo || {};
      const sid = params?.sessionId;
      console.log("attachedToTarget:", info.type, (info.url || "").slice(0, 180), "sid=", sid);
      if (sid) {
        await enableForSession(ws, sid, `${info.type}:${(info.url || "").slice(0, 120)}`);
        send(ws, "Target.setAutoAttach", { autoAttach: true, waitForDebuggerOnStart: false, flatten: true }, sid);
        send(ws, "Runtime.runIfWaitingForDebugger", {}, sid);
      }
      return;
    }

    if (method === "Network.requestWillBeSent") {
      const r = params.request;
      requests.set(params.requestId, {
        requestId: params.requestId,
        url: r.url,
        method: r.method,
        headers: r.headers,
        postData: r.postData || null,
        timestamp: params.timestamp,
        type: params.type,
        documentURL: params.documentURL,
        initiator: params.initiator?.type,
        sessionId,
      });
      const u = r.url;
      if (/pridebet|\/api|login|auth|token|session|graphql|user|account|bet|deposit|withdraw|cashout|aviator|spribe|engagd|transaction|history|round|game|payout|wallet|balance|payment|operator|tournament|jackpot|spin/i.test(u)) {
        console.log(">>", r.method, u.slice(0, 220));
      }
    } else if (method === "Network.responseReceived") {
      const entry = requests.get(params.requestId);
      if (entry) {
        entry.status = params.response.status;
        entry.statusText = params.response.statusText;
        entry.responseHeaders = params.response.headers;
        entry.mimeType = params.response.mimeType;
        entry.remoteIPAddress = params.response.remoteIPAddress;
      }
    } else if (method === "Network.loadingFinished") {
      const entry = requests.get(params.requestId);
      if (entry) {
        entry.finished = true;
        entry.encodedDataLength = params.encodedDataLength;
        const u = entry.url || "";
        const interesting = /pridebet|\/api|login|auth|token|session|graphql|user|account|bet|deposit|withdraw|cashout|aviator|spribe|engagd|transaction|history|round|game|payout|wallet|balance|payment|operator|tournament|jackpot|spin/i.test(u);
        if (interesting) {
          try {
            const body = await sendAndWait(ws, "Network.getResponseBody", { requestId: params.requestId }, sessionId);
            if (body && body.body !== undefined) {
              entry.responseBody = body.body;
              entry.responseBodyBase64 = body.base64Encoded || false;
            }
          } catch (e) {
            entry.responseBodyError = String(e);
          }
        }
        log(entry);
        const u2 = entry.url || "";
        if (/pridebet|\/api|login|auth|token|session|graphql|user|account|bet|deposit|withdraw|cashout|aviator|spribe|engagd|transaction|history|round|game|payout|wallet|balance|payment|operator|tournament|jackpot|spin/i.test(u2)) {
          summary.push({
            method: entry.method,
            url: entry.url,
            status: entry.status,
            requestHeaders: entry.headers,
            postData: entry.postData,
            responseHeaders: entry.responseHeaders,
            responseBody: entry.responseBody ? String(entry.responseBody).slice(0, 8000) : null,
          });
          fs.writeFileSync(summaryFile, JSON.stringify(summary, null, 2));
          console.log("<<", entry.status, entry.method, entry.url.slice(0, 220));
        }
      }
    } else if (method === "Network.loadingFailed") {
      const entry = requests.get(params.requestId);
      if (entry) {
        entry.failed = true;
        entry.errorText = params.errorText;
        entry.blockedReason = params.blockedReason;
        log(entry);
      }
    } else if (method === "Network.webSocketCreated") {
      const meta = { requestId: params.requestId, url: params.url, initiator: params.initiator, sessionId, time: Date.now() };
      wsMeta.set(params.requestId, meta);
      logWs({ type: "wsCreated", ...meta });
      console.log("WS CREATED:", params.url);
    } else if (method === "Network.webSocketWillSendHandshakeRequest") {
      const meta = wsMeta.get(params.requestId) || {};
      logWs({ type: "wsHandshakeReq", requestId: params.requestId, url: meta.url, request: params.request, time: Date.now() });
    } else if (method === "Network.webSocketHandshakeResponseReceived") {
      const meta = wsMeta.get(params.requestId) || {};
      logWs({ type: "wsHandshakeResp", requestId: params.requestId, url: meta.url, response: params.response, time: Date.now() });
      console.log("WS HANDSHAKE:", meta.url || params.requestId);
    } else if (method === "Network.webSocketFrameSent") {
      const meta = wsMeta.get(params.requestId) || {};
      logWs({ type: "wsSent", requestId: params.requestId, url: meta.url, timestamp: params.timestamp, payloadData: params.response?.payloadData, opcode: params.response?.opcode, time: Date.now() });
      const p = String(params.response?.payloadData || "");
      if (p) console.log("WS SEND", (meta.url || "").slice(0, 80), "=>", p.slice(0, 260));
    } else if (method === "Network.webSocketFrameReceived") {
      const meta = wsMeta.get(params.requestId) || {};
      logWs({ type: "wsRecv", requestId: params.requestId, url: meta.url, timestamp: params.timestamp, payloadData: params.response?.payloadData, opcode: params.response?.opcode, time: Date.now() });
      const p = String(params.response?.payloadData || "");
      if (p) console.log("WS RECV", (meta.url || "").slice(0, 80), "<=", p.slice(0, 260));
    } else if (method === "Network.webSocketClosed") {
      const meta = wsMeta.get(params.requestId) || {};
      logWs({ type: "wsClosed", requestId: params.requestId, url: meta.url, timestamp: params.timestamp, time: Date.now() });
      console.log("WS CLOSED:", meta.url || params.requestId);
    } else if (method === "Network.webSocketFrameError") {
      const meta = wsMeta.get(params.requestId) || {};
      logWs({ type: "wsError", requestId: params.requestId, url: meta.url, errorMessage: params.errorMessage, time: Date.now() });
      console.log("WS ERROR:", meta.url || params.requestId, params.errorMessage);
    }
  };

  send(ws, "Target.setDiscoverTargets", { discover: true });
  send(ws, "Target.setAutoAttach", { autoAttach: true, waitForDebuggerOnStart: false, flatten: true });
  send(ws, "Network.enable", { maxTotalBufferSize: 20000000, maxResourceBufferSize: 10000000, maxPostDataSize: 65536 });
  send(ws, "Page.enable", {});
  send(ws, "Runtime.enable", {});

  const targets = await sendAndWait(ws, "Target.getTargets", {});
  const list = (targets.targetInfos || []);
  console.log("targets:", JSON.stringify(list.map(t => ({ type: t.type, url: (t.url || "").slice(0, 160), attached: t.attached })), null, 2));

  for (const t of list) {
    if (["page", "iframe", "webview", "background_page", "app", "shared_worker", "worker"].includes(t.type)) {
      try {
        const attach = await sendAndWait(ws, "Target.attachToTarget", { targetId: t.targetId, flatten: true });
        const sid = attach.sessionId;
        if (sid) {
          await enableForSession(ws, sid, `${t.type}:${(t.url || "").slice(0, 120)}`);
          send(ws, "Target.setAutoAttach", { autoAttach: true, waitForDebuggerOnStart: false, flatten: true }, sid);
        }
      } catch (e) {
        console.log("attach error", t.type, t.url, e?.message || e);
      }
    }
  }

  console.log("capture2 running. writing to", outFile);
  console.log("ws capture:", wsFile);
  console.log("summary:", summaryFile);

  process.on("SIGINT", () => {
    fs.writeFileSync(summaryFile, JSON.stringify(summary, null, 2));
    console.log("saved summary with", summary.length, "entries");
    process.exit(0);
  });
  process.on("SIGTERM", () => {
    fs.writeFileSync(summaryFile, JSON.stringify(summary, null, 2));
    process.exit(0);
  });
}

main().catch(e => { console.error(e); process.exit(1); });
