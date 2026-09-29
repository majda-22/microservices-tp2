"""Vérification HTTP de l'architecture démarrée par start.sh."""
from httpcheck import *
HERE=Path(__file__).resolve().parent
for service,port in [('discovery',8761),('config',8889),('customer',8281),('inventory',8282),('billing',8283),('gateway',8888)]:
 s,b=wait_json(f'http://localhost:{port}/actuator/health',lambda s,b:s==200 and b.get('status')=='UP')
 check(f'{service}: health UP',True)
for attempt in range(60):
 s,registry=request('http://localhost:8761/eureka/apps',headers={'Accept':'application/json'})
 if s==200 and len(registry.get('applications',{}).get('application',[]))>=5:break
 time.sleep(2)
names={a['name'] for a in registry['applications']['application']}
check('Eureka registration',{'CUSTOMER-SERVICE','INVENTORY-SERVICE','BILLING-SERVICE','GATEWAY-SERVICE','CONFIG-SERVICE'}<=names,sorted(names))
s,config=request('http://localhost:8889/customer-service/default')
check('Configuration served from Git',s==200 and bool(config.get('version')) and any('spring.datasource.url' in p['source'] for p in config['propertySources']))
s,message=request('http://localhost:8281/config-info');check('Refresh-scoped configuration controller',s==200 and 'Majda' in message['message'])
s,customers=wait_json('http://localhost:8888/customer-service/customers')
check('Dynamic gateway customer routing',s==200 and customers[0]['name']=='Majda Ait Lamouden')
s,products=request('http://localhost:8888/inventory-service/products')
check('Dynamic gateway product routing',s==200 and len(products)==3)
s,bill=wait_json('http://localhost:8888/billing-service/api/bills/1',lambda s,b:s==200 and not b.get('degraded',True))
check('Feign invoice enrichment',s==200 and bill['customer']['name']=='Majda Ait Lamouden' and len(bill['items'])==2 and not bill['degraded'])
check('Persisted invoice total',bill['total']==13800,bill['total'])
s,new=request('http://localhost:8281/customers','POST',{'name':'Client de vérification','email':'test@example.test'})
check('Customer creation',s==201)
s,_=request(f"http://localhost:8281/customers/{new['id']}",'PUT',{'name':'Client modifié','email':'changed@example.test'});check('Customer update',s==200)
s,_=request(f"http://localhost:8281/customers/{new['id']}",'DELETE');check('Customer deletion',s==204)
s,_=request(f"http://localhost:8281/customers/{new['id']}");check('Missing customer status',s==404)
s,_=request('http://localhost:8281/customers','POST',{'name':'Invalide','email':'bad-email'});check('Invalid email rejected',s==400)
s,_=request('http://localhost:8282/products','POST',{'name':'Produit invalide','price':-1,'quantity':5});check('Negative product price rejected',s==400)
s,static=wait_json('http://localhost:8890/customer-service/customers');check('Static gateway routing',s==200 and len(static)==len(customers))
s,refresh=request('http://localhost:8281/actuator/refresh','POST',b'');check('Configuration refresh endpoint',s==200)
for port in [8281,8282,8283]:
 s,spec=request(f'http://localhost:{port}/v3/api-docs');check(f'OpenAPI {port}',s==200 and bool(spec['paths']))
save(HERE/'results.json')
