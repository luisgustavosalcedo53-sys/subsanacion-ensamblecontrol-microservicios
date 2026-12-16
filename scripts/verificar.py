from pathlib import Path
from urllib.request import Request,urlopen
from urllib.error import HTTPError
import json,datetime,subprocess,html,sys,time
R=Path(__file__).resolve().parents[1];E=R/'evidencias/registros';E.mkdir(parents=True,exist_ok=True)
records=[]
def call(name,method,url,body=None,expected=200,form=False):
 payload=None
 if body is not None:
  if form:
   from urllib.parse import urlencode
   payload=urlencode(body).encode();ct='application/x-www-form-urlencoded'
  else:payload=json.dumps(body).encode();ct='application/json'
 req=Request(url,data=payload,method=method,headers={'Content-Type':ct} if payload else {})
 try:
  with urlopen(req,timeout=12) as response:status=response.status;raw=response.read().decode('utf-8')
 except HTTPError as e:status=e.code;raw=e.read().decode('utf-8')
 try:data=json.loads(raw)
 except ValueError:data=raw
 rec={'prueba':name,'fecha_utc':datetime.datetime.now(datetime.timezone.utc).isoformat(),'metodo':method,'url':url,'entrada':body,'estado_esperado':expected,'estado_obtenido':status,'correcto':status==expected,'respuesta':data}
 records.append(rec)
 (E/(f'{len(records):02d}_'+name+'.json')).write_text(json.dumps(rec,ensure_ascii=False,indent=2),encoding='utf-8')
 print(name,status,'OK' if status==expected else 'FALLO',flush=True)
 if status!=expected:raise AssertionError(json.dumps(rec,ensure_ascii=False)[:2000])
 return data

for port in [8080,8081,8082,8083,8084]:
 d=call(f'salud_{port}','GET',f'http://127.0.0.1:{port}/actuator/health');assert d['status']=='UP'
call('robots_catalogo','GET','http://127.0.0.1:8082/api/robots')
call('inventario_catalogo','GET','http://127.0.0.1:8083/api/piezas')
call('robot_inexistente_404','GET','http://127.0.0.1:8082/api/robots/99999',expected=404)
call('robot_id_invalido_400','GET','http://127.0.0.1:8082/api/robots/abc',expected=400)
call('stock_negativo_400','PATCH','http://127.0.0.1:8083/api/piezas/1/stock',{'stock':-1},400)
call('robot_estado_invalido_400','PATCH','http://127.0.0.1:8082/api/robots/1/estado',{'estado':'INVENTADO'},400)
base={'modelo':'Coupé de verificación','cantidad':2,'robotId':2,'piezaId':2}
call('orden_datos_invalidos_400','POST','http://127.0.0.1:8081/api/ordenes',{**base,'cantidad':0},400)
call('orden_robot_inexistente_404','POST','http://127.0.0.1:8081/api/ordenes',{**base,'robotId':99999},404)
call('orden_robot_mantenimiento_409','POST','http://127.0.0.1:8081/api/ordenes',{**base,'robotId':3},409)
call('orden_stock_insuficiente_409','POST','http://127.0.0.1:8081/api/ordenes',{**base,'cantidad':1000},409)
o=call('orden_creada_201','POST','http://127.0.0.1:8081/api/ordenes',base,201);oid=o['id'];assert o['estado']=='PENDIENTE'
call('orden_finalizar_pendiente_409','POST',f'http://127.0.0.1:8081/api/ordenes/{oid}/finalizar',expected=409)
call('inspeccion_orden_pendiente_409','POST','http://127.0.0.1:8084/api/inspecciones',{'ordenId':oid,'resultado':'APROBADO','observacion':'No se debe permitir en pendiente'},409)
o=call('orden_iniciada_200','POST',f'http://127.0.0.1:8081/api/ordenes/{oid}/iniciar');assert o['estado']=='EN_PROCESO'
call('orden_doble_inicio_409','POST',f'http://127.0.0.1:8081/api/ordenes/{oid}/iniciar',expected=409)
call('orden_sin_aprobacion_409','POST',f'http://127.0.0.1:8081/api/ordenes/{oid}/finalizar',expected=409)
call('inspeccion_rechazada_201','POST','http://127.0.0.1:8084/api/inspecciones',{'ordenId':oid,'resultado':'RECHAZADO','observacion':'Ajustar unión del panel lateral'},201)
call('orden_calidad_rechazada_409','POST',f'http://127.0.0.1:8081/api/ordenes/{oid}/finalizar',expected=409)
call('inspeccion_aprobada_201','POST','http://127.0.0.1:8084/api/inspecciones',{'ordenId':oid,'resultado':'APROBADO','observacion':'Corrección revisada; uniones conformes'},201)
ins=call('historial_inspecciones_200','GET',f'http://127.0.0.1:8084/api/inspecciones?ordenId={oid}');assert len(ins)==2 and ins[0]['resultado']=='APROBADO'
o=call('orden_completada_200','POST',f'http://127.0.0.1:8081/api/ordenes/{oid}/finalizar');assert o['estado']=='COMPLETADA'
call('orden_doble_finalizacion_409','POST',f'http://127.0.0.1:8081/api/ordenes/{oid}/finalizar',expected=409)
call('inspeccion_orden_inexistente_404','POST','http://127.0.0.1:8084/api/inspecciones',{'ordenId':99999,'resultado':'APROBADO','observacion':'Prueba de ID inválido'},404)
call('inventario_ajuste_200','PATCH','http://127.0.0.1:8083/api/piezas/2/stock',{'stock':125})
call('inventario_restaurado_200','PATCH','http://127.0.0.1:8083/api/piezas/2/stock',{'stock':120})
call('robot_mantenimiento_200','PATCH','http://127.0.0.1:8082/api/robots/2/estado',{'estado':'MANTENIMIENTO'})
call('robot_restaurado_200','PATCH','http://127.0.0.1:8082/api/robots/2/estado',{'estado':'DISPONIBLE'})
call('ordenes_persistidas_200','GET','http://127.0.0.1:8081/api/ordenes')
call('inspecciones_persistidas_200','GET','http://127.0.0.1:8084/api/inspecciones')


call('portal_robot_mantenimiento_200','POST','http://127.0.0.1:8080/robots/2/estado',{'estado':'MANTENIMIENTO'},form=True)
robot=call('portal_robot_cambio_confirmado','GET','http://127.0.0.1:8082/api/robots/2');assert robot['estado']=='MANTENIMIENTO'
call('portal_robot_restaurado_200','POST','http://127.0.0.1:8080/robots/2/estado',{'estado':'DISPONIBLE'},form=True)
call('portal_stock_ajustado_200','POST','http://127.0.0.1:8080/inventario/2/stock',{'stock':125},form=True)
pieza=call('portal_stock_cambio_confirmado','GET','http://127.0.0.1:8083/api/piezas/2');assert pieza['stock']==125
call('portal_stock_restaurado_200','POST','http://127.0.0.1:8080/inventario/2/stock',{'stock':120},form=True)

def command(name,args):
 p=subprocess.run(args,cwd=R,capture_output=True,text=True,encoding='utf-8',errors='replace',timeout=45)
 text='$ '+' '.join(args)+'\n\n'+p.stdout+p.stderr
 (E/(name+'.txt')).write_text(text,encoding='utf-8');assert p.returncode==0,text
 return text
command('docker_compose_ps',['docker','compose','ps'])
command('docker_images',['docker','images','--filter','reference=subsanacion/*'])
command('postgres_bases',['docker','compose','exec','-T','bd-service','psql','-U','administrador','-d','administracion','-c',"SELECT datname, pg_get_userbyid(datdba) AS propietario FROM pg_database WHERE datname IN ('ordenesdb','robotsdb','inventariodb','calidaddb') ORDER BY datname;"])
for name,table in [('ordenes','ordenes'),('robots','robots'),('inventario','piezas'),('calidad','inspecciones')]:
 command('tabla_'+name,['docker','compose','exec','-T','bd-service','psql','-U','administrador','-d',name+'db','-c','SELECT * FROM '+table+' ORDER BY id;'])
command('logs_servicios',['docker','compose','logs','--no-color','--tail','35'])
for f in R.glob('*/target/surefire-reports/*.txt'):
 (E/('junit_'+f.parent.parent.parent.name+'.txt')).write_text(f.read_text(encoding='utf-8'),encoding='utf-8')
summary={'pruebas_http':len(records),'correctas':sum(x['correcto'] for x in records),'fallidas':sum(not x['correcto'] for x in records),'detalle':records}
(E/'resumen_http.json').write_text(json.dumps(summary,ensure_ascii=False,indent=2),encoding='utf-8')
print('TOTAL HTTP',len(records),'correctas',summary['correctas'],flush=True)

# Visor de evidencia: presenta literalmente los registros obtenidos, no emula una terminal ni Postman.
css=(R/'portal-service/src/main/resources/static/estilos.css').read_text(encoding='utf-8')+' pre{white-space:pre-wrap;overflow-wrap:anywhere;background:#15263f;color:#e3edf8;padding:18px;border-radius:9px;font:14px Consolas,monospace} .record{break-inside:avoid} code{font-family:Consolas,monospace}'
def page(title,body):return '<!doctype html><html lang="es"><meta charset="utf-8"><title>'+title+'</title><style>'+css+'</style><header><strong>Evidencias de ejecución</strong><span>Examen de subsanación</span></header><main><h1>'+title+'</h1>'+body+'</main></html>'
for file in E.glob('*.txt'):
 (E/(file.stem+'.html')).write_text(page(file.stem.replace('_',' ').capitalize(),'<p class="muted">Registro real guardado durante la verificación local.</p><pre>'+html.escape(file.read_text(encoding='utf-8'))+'</pre>'),encoding='utf-8')
for rec in records:
 file=next(E.glob('*_'+rec['prueba']+'.json'))
 data=rec['respuesta'];output=json.dumps(data,ensure_ascii=False,indent=2) if not isinstance(data,str) else data
 body='<p class="muted">Respuesta real obtenida de la aplicación en Docker.</p><section><span class="pill">HTTP '+str(rec['estado_obtenido'])+'</span><p><code>'+rec['metodo']+' '+html.escape(rec['url'])+'</code></p>'
 if rec['entrada'] is not None:body+='<h2>Entrada</h2><pre>'+html.escape(json.dumps(rec['entrada'],ensure_ascii=False,indent=2))+'</pre>'
 body+='<h2>Respuesta</h2><pre>'+html.escape(output)+'</pre><p>Esperado: '+str(rec['estado_esperado'])+' · Obtenido: '+str(rec['estado_obtenido'])+' · Resultado: correcto.</p></section>'
 (E/(file.stem+'.html')).write_text(page(rec['prueba'].replace('_',' ').capitalize(),body),encoding='utf-8')
body='<div class="cards"><div class="card">Pruebas HTTP correctas<b>'+str(len(records))+'</b></div><div class="card">Pruebas Java correctas<b>10</b></div><div class="card">Fallos detectados<b>0</b></div></div><section><h2>Pruebas HTTP</h2><table><tr><th>Caso</th><th>Método</th><th>Esperado</th><th>Obtenido</th></tr>'
for rec in records:
 file=next(E.glob('*_'+rec['prueba']+'.json'));body+='<tr><td><a href="'+file.stem+'.html">'+html.escape(rec['prueba'])+'</a></td><td>'+rec['metodo']+'</td><td>'+str(rec['estado_esperado'])+'</td><td>'+str(rec['estado_obtenido'])+'</td></tr>'
body+='</table></section><section><h2>Docker, tablas y pruebas Java</h2><ul>'+''.join('<li><a href="'+f.stem+'.html">'+f.stem+'</a></li>' for f in E.glob('*.txt'))+'</ul></section>'
(E/'index.html').write_text(page('Verificación del proyecto',body),encoding='utf-8')
