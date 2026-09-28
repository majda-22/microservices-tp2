"""Injecte une panne du service client lancé par start.sh et vérifie le repli."""
from httpcheck import *
import os, signal
ROOT=Path(__file__).resolve().parents[1]
pid=int((ROOT/'.runtime/customer-service.pid').read_text())
cmd=Path(f'/proc/{pid}/cmdline').read_text()
assert 'customer-service/target/customer-service-1.0.0.jar' in cmd,'PID non associé au service de ce TP'
os.kill(pid,signal.SIGTERM)
time.sleep(3)
s,bill=request('http://localhost:8283/api/bills/1')
check('Invoice remains available during customer failure',s==200)
check('Response explicitly marked degraded',bill['degraded'] is True and bill['customer']['degraded'] is True)
check('Stored invoice total is preserved',bill['total']==13800)
(ROOT/'verification/fallback-response.json').write_text(json.dumps(bill,ensure_ascii=False,indent=2)+'\n')
save(ROOT/'verification/failure-results.json')
