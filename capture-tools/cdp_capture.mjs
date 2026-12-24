import fs from "fs";
import path from "path";

const outDir = process.argv[2] || ".";
const outFile = path.join(outDir, "network_capture.jsonl");
const summaryFile = path.join(outDir, "endpoints_summary.json");
const port = process.argv[3] || "9222";

const requests = new Map();
const summary = [];

function log(obj) {
  fs.appendFileSync(outFile, JSON.stringify(obj) + "\n");
}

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
  return new Promise((resolve, reject) => {
    const msgId = send(ws, method, params, sessionId);
    pending.set(msgId, { resolve, reject, method });
    setTimeout(() => {
      if (pending.has(msgId)) { pending.delete(msgId); resolve({ timeout: true, method }); }
    }, 15000);
  });
}

async function main() {
  fs.mkdirSync(outDir, { recursive: true });
  fs.writeFileSync(outFile, "");
  const wsUrl = await getWsUrl();
  console.log("WS:", wsUrl);
  const ws = await connect(wsUrl);
  console.log("connected");

  ws.onmessage = async (ev) => {
    const msg = JSON.parse(ev.data);
    if (msg.id && pending.has(msg.id)) {
      const p = pending.get(msg.id);
      pending.delete(msg.id);
      if (msg.error) p.resolve({ error: msg.error });
      else p.resolve(msg.result || {});
      return;
    }
    const { method, params, sessionId } = msg;
    if (!method) return;

    if (method === "Network.requestWillBeSent") {
      const r = params.request;
      const entry = {
        requestId: params.requestId,
        url: r.url,
        method: r.method,
        headers: r.headers,
        postData: r.postData || null,
        timestamp: params.timestamp,
        type: params.type,
        documentURL: params.documentURL,
      };
      requests.set(params.requestId, entry);
      // log lightweight
      const u = r.url;
      if (u.includes("pridebet") || u.includes("api") || u.includes("login") || u.includes("auth") || u.includes("token") || u.includes("session") || u.includes("graphql")) {
        console.log(">>", r.method, u.slice(0, 200));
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
        // try to get body for interesting requests
        const u = entry.url || "";
        const interesting = u.includes("pridebet") || u.includes("/api") || u.includes("login") || u.includes("auth") || u.includes("token") || u.includes("session") || u.includes("graphql") || u.includes("user") || u.includes("account") || u.includes("bet");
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
        if (u2.includes("pridebet") || u2.includes("/api") || u2.includes("login") || u2.includes("auth") || u2.includes("token") || u2.includes("session") || u2.includes("graphql") || u2.includes("user") || u2.includes("account") || u2.includes("bet")) {
          summary.push({
            method: entry.method,
            url: entry.url,
            status: entry.status,
            requestHeaders: entry.headers,
            postData: entry.postData,
            responseHeaders: entry.responseHeaders,
            responseBody: entry.responseBody ? String(entry.responseBody).slice(0, 4000) : null,
          });
          fs.writeFileSync(summaryFile, JSON.stringify(summary, null, 2));
          console.log("<<", entry.status, entry.method, entry.url.slice(0, 200));
        }
      }
    } else if (method === "Network.loadingFailed") {
      const entry = requests.get(params.requestId);
      if (entry) {
        entry.failed = true;
        entry.errorText = params.errorText;
        log(entry);
      }
    }
  };

  // Enable on existing targets via auto-attach
  send(ws, "Target.setAutoAttach", { autoAttach: true, waitForDebuggerOnStart: false, flatten: true });
  send(ws, "Network.enable", { maxTotalBufferSize: 10000000, maxResourceBufferSize: 5000000 });
  send(ws, "Page.enable", {});
  send(ws, "Runtime.enable", {});

  // Also attach to existing page targets
  const targets = await sendAndWait(ws, "Target.getTargets", {});
  console.log("targets:", JSON.stringify((targets.targetInfos || []).map(t => ({type:t.type, url:t.url, attached:t.attached})).slice(0,10)));

  // For each page target, attach and enable network
  for (const t of (targets.targetInfos || [])) {
    if (t.type === "page") {
      try {
        const attach = await sendAndWait(ws, "Target.attachToTarget", { targetId: t.targetId, flatten: true });
        const sid = attach.sessionId;
        if (sid) {
          send(ws, "Network.enable", { maxTotalBufferSize: 10000000, maxResourceBufferSize: 5000000 }, sid);
          send(ws, "Page.enable", {}, sid);
          send(ws, "Runtime.enable", {}, sid);
          console.log("attached to page", t.url, "session", sid);
        }
      } catch (e) {
        console.log("attach error", e.message);
      }
    }
  }

  console.log("capture running. writing to", outFile);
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
