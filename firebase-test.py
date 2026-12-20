"""Jalankan setelah Firebase Emulator Suite (Auth + RTDB) hidup.
Menguji aturan akses untuk usulan fasilitas, bukan uji UI Android."""
import json, urllib.request as u, urllib.error, time, uuid
def api(url,data=None,method=None):
    req=u.Request(url,data=json.dumps(data).encode() if data is not None else None,
                  headers={'Content-Type':'application/json'},method=method)
    with u.urlopen(req,timeout=15) as response:
        return json.load(response)
def account():
    return api("http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/accounts:signUp?key=local",{"returnSecureToken":True})
a,b=account(),account()
sid=str(uuid.uuid4())
base=f"http://127.0.0.1:9000/facility_suggestions/{a['localId']}/{sid}.json?ns=demo-qrkota-default-rtdb"
own=base+"&auth="+a["idToken"]
foreign=base+"&auth="+b["idToken"]
data={"name":"Taman uji","location":"Pekanbaru, Riau","createdAt":int(time.time()*1000)-1000}
assert api(own,data,'PUT')==data
assert api(own)==data
# Same ID retry can update its entry, not generate a duplicate.
assert api(own,data,'PUT')==data
def denied(url,payload=None,method=None):
    try: api(url,payload,method)
    except urllib.error.HTTPError as exc: assert exc.code in (401,403),exc.code
    else: raise AssertionError("Access should be denied")
denied(foreign)
denied(foreign,data,'PUT')
denied(base)
denied(own,{**data,"name":""},'PUT')
denied(own,{**data,"unwanted":"extra"},'PUT')
denied(own,method='DELETE')
print("PASS: own write/read and stable retry; unauthenticated/foreign read, invalid data, extra field and delete denied")
