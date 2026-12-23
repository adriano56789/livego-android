import urllib.request
import json

url = "https://inference.dahl.global/v1/auth/signin"
data = json.dumps({"impressão digital": "dahl_C8t25E7BLchSdNiuapTdALZTzyHCYp31v"}).encode("utf-8")

req = urllib.request.Request(url, data=data, headers={"Content-Type": "application/json"}, method="POST")

try:
    with urllib.request.urlopen(req) as response:
        result = response.read().decode("utf-8")
        print("Autenticação realizada com sucesso!")
        print(result)
except Exception as e:
    print(f"Erro na autenticação: {e}")
