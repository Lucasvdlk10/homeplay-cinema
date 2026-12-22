from pathlib import Path
import ipaddress
import json

HERE = Path(__file__).resolve().parent
PRIVATE = HERE / 'private'
config_path = HERE / 'config.local.json'
if not config_path.exists():
    config_path = HERE / 'config.example.json'
config = json.loads(config_path.read_text(encoding='utf-8-sig'))
SERVER = str(ipaddress.IPv4Address(config['server_ip']))
MEDIA = (HERE / config['media_dir']).resolve()
