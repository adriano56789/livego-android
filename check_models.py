import urllib.request
import json

url = "https://inference.dahl.global/v1/models"
api_key = "dahl_C8t25E7BLchSdNiuapTdALZTzyHCYp31v"

req = urllib.request.Request(
    url,
    headers={"Authorization": f"Bearer {api_key}"},
    method="GET"
)

try:
    with urllib.request.urlopen(req) as resp:
        data = json.loads(resp.read().decode("utf-8"))
        print(json.dumps(data, indent=2))
except Exception as e:
    print(f"Erro ao consultar modelos: {e}")
