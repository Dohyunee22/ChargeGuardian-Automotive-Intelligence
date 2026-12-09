"""Optional Chromium acceptance test; install Playwright separately."""
import importlib.util, os, pathlib, sys, threading
from playwright.sync_api import sync_playwright, expect
root=pathlib.Path(__file__).resolve().parents[1]
spec=importlib.util.spec_from_file_location('cg_server',root/'lab'/'server.py');mod=importlib.util.module_from_spec(spec);spec.loader.exec_module(mod)
server=mod.make_server(sys.argv[1],0);thread=threading.Thread(target=server.serve_forever,daemon=True);thread.start()
try:
    with sync_playwright() as p:
        opts={'headless':True}; executable=os.environ.get('CG_CHROMIUM')
        if executable:opts['executable_path']=executable
        b=p.chromium.launch(**opts);page=b.new_page(viewport={'width':1280,'height':900});errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
        page.goto(f'http://127.0.0.1:{server.server_port}/');page.locator('button[type=submit]').click();expect(page.locator('#status')).to_contain_text('PROPOSED');expect(page.locator('#trace li').last).to_contain_text('ACKNOWLEDGED');expect(page.locator('#choices')).to_contain_text('24.80%')
        page.locator('#sequence').select_option('EXPIRE');expect(page.locator('#choices')).to_be_empty();page.locator('button[type=submit]').click();expect(page.locator('#status')).to_contain_text('검토 무효화');expect(page.locator('#trace li').last).to_contain_text('EXPIRED')
        page.locator('#event').select_option('OFFLINE');page.locator('#sequence').select_option('ACK');page.locator('button[type=submit]').click();expect(page.locator('#trace li').last).to_contain_text('REJECTED');expect(page.locator('#choices')).to_be_empty()
        page.locator('#event').select_option('NORMAL');page.locator('button[type=submit]').click();expect(page.locator('#status')).to_contain_text('PROPOSED');page.locator('#theme').click();expect(page.locator('body')).to_have_class('light');page.locator('#theme').click();expect(page.locator('body')).to_have_class('contrast')
        page.locator('#capacity').fill('120');expect(page.locator('#choices')).to_be_empty();page.locator('button[type=submit]').click();expect(page.locator('#choices')).to_contain_text('28.40%')
        with page.expect_download() as pending: page.locator('#export').click()
        assert pending.value.suggested_filename=='chargeguardian-simulation.json'
        page.locator('[data-preset=outage]').click();expect(page.locator('#choices')).to_be_empty();page.locator('button[type=submit]').click();expect(page.locator('#trace li').last).to_contain_text('REJECTED')
        page.set_viewport_size({'width':390,'height':844});assert page.evaluate('document.documentElement.scrollWidth <= innerWidth');assert not errors,errors
        b.close();print('PASS: actual Kotlin request, ACK, input invalidation, expiry, outage, theme, mobile viewport, no page errors')
finally:server.shutdown();server.server_close();thread.join()
