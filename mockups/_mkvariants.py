import re, pathlib
p = pathlib.Path('mockup.html')
s = p.read_text(encoding='utf-8')
# create 3 variants: splash, login, home
def write_variant(name, css_extra):
    out = s.replace('</style>', css_extra + '\n  </style>')
    (p.parent / name).write_text(out, encoding='utf-8')

splash_css = r'''
    .splash{animation:none !important; opacity:1 !important; visibility:visible !important; transform:none !important;}
    .login,.dash{display:none !important;}
'''
login_css = r'''
    .splash{display:none !important;}
    .login{opacity:1 !important; transform:none !important; animation:none !important;}
    .dash{display:none !important;}
'''
home_css = r'''
    .splash{display:none !important;}
    .login{display:none !important;}
    .dash{opacity:1 !important; transform:none !important; animation:none !important;}
    .balValue{font-size:38px;}
'''
write_variant('mockup_splash.html', splash_css)
write_variant('mockup_login.html', login_css)
write_variant('mockup_home.html', home_css)
print('ok')
