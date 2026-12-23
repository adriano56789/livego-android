import urllib.request
import urllib.parse
import http.cookiejar
import json

base_url = "https://inference.dahl.global/v1"
fingerprint = "13537ff0ee802db05bdffb9d23070f24"
api_key = "dahl_C8t25E7BLchSdNiuapTdALZTzyHCYp31v"
amount = 10000000

# Setup cookie jar
cookie_jar = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cookie_jar))
urllib.request.install_opener(opener)

print("1. Realizando login para obter sessão...")
signin_url = f"{base_url}/auth/signin"
payloads_to_try = [
    {"fingerprint": fingerprint},
    {"impressão digital": fingerprint}
]

logged_in = False
for payload in payloads_to_try:
    try:
        data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        req = urllib.request.Request(
            signin_url,
            data=data,
            headers={"Content-Type": "application/json; charset=utf-8"},
            method="POST"
        )
        with urllib.request.urlopen(req) as resp:
            res_text = resp.read().decode("utf-8")
            print(f"Login realizado com sucesso! Resposta: {res_text}")
            logged_in = True
            break
    except Exception as e:
        print(f"Tentativa falhou: {e}")

if not logged_in:
    print("Erro: Todas as tentativas de login falharam.")
    exit(1)

print("\n2. Listando chaves de API...")
keys_url = f"{base_url}/account/keys"
key_id = None
try:
    req = urllib.request.Request(keys_url, method="GET")
    with urllib.request.urlopen(req) as resp:
        keys_data = json.loads(resp.read().decode("utf-8"))
        print("Chaves encontradas:")
        print(json.dumps(keys_data, indent=2))

        keys_list = keys_data.get("keys", []) if isinstance(keys_data, dict) else keys_data
        if isinstance(keys_list, list):
            for k in keys_list:
                if isinstance(k, dict) and (k.get("token") == api_key or k.get("key") == api_key or k.get("id") == api_key):
                    key_id = k.get("id")
                    break
            if not key_id and len(keys_list) > 0:
                key_id = keys_list[0].get("id")
                print(f"Usando a primeira chave listada com ID: {key_id}")

        if not key_id:
            key_id = input("Digite o key_id da sua chave: ")
except Exception as e:
    print(f"Erro ao listar chaves: {e}")
    exit(1)

print(f"\n3. Alocando {amount} tokens para a chave ID {key_id}...")
allocate_url = f"{base_url}/account/allocate"
alloc_payload = {"key_id": key_id, "amount": amount}
data = json.dumps(alloc_payload).encode("utf-8")
req = urllib.request.Request(
    allocate_url,
    data=data,
    headers={"Content-Type": "application/json"},
    method="POST"
)
try:
    with urllib.request.urlopen(req) as resp:
        res_text = resp.read().decode("utf-8")
        print("Tokens alocados com sucesso!")
        print(res_text)
except Exception as e:
    print(f"Erro ao alocar tokens: {e}")
