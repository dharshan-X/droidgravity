from typing import Dict, Any, Optional

try:
    from . import client
except ImportError:
    import client

def notify(title: str, message: str, progress: Optional[int] = None, tag: str = "agy_status", channel: str = "agy_tasks", ongoing: bool = False) -> Dict[str, Any]:
    payload = {"action": "post", "title": title, "message": message, "tag": tag, "channel": channel}
    if progress is not None:
        payload["progress"] = max(0, min(100, progress))
    if ongoing:
        payload["ongoing"] = True
    return client.send_command("notify", payload)

def cancel_notify(tag: str = "agy_status", notification_id: int = 1001) -> Dict[str, Any]:
    return client.send_command("notify", {"action": "cancel", "tag": tag, "id": notification_id})

def open_url(url: str) -> Dict[str, Any]:
    return client.send_command("open_url", {"url": url})

def wakelock(acquire: bool = True, tag: str = "agy_task") -> Dict[str, Any]:
    action = "acquire" if acquire else "release"
    return client.send_command("wakelock", {"action": action, "tag": tag})

def clipboard_set(text: str) -> Dict[str, Any]:
    return client.send_command("clipboard", {"action": "set", "text": text})

def clipboard_get() -> Dict[str, Any]:
    return client.send_command("clipboard", {"action": "get"})

def system_info() -> Dict[str, Any]:
    return client.send_command("system_info")

def network_status(refresh: bool = False) -> Dict[str, Any]:
    return client.send_command("network_status", {"refresh": bool(refresh)})

def ssh_status() -> Dict[str, Any]:
    return client.send_command("ssh_status")

def ssh_control(action: str) -> Dict[str, Any]:
    return client.send_command("ssh_control", {"action": action})

def ssh_config(**kwargs: Any) -> Dict[str, Any]:
    return client.send_command("ssh_config", dict(kwargs))

def ssh_add_key(key: str) -> Dict[str, Any]:
    return client.send_command("ssh_add_key", {"key": key})

def ssh_set_password(password: str) -> Dict[str, Any]:
    return client.send_command("ssh_set_password", {"password": password})

def ssh_remote_hosts(config_file: Optional[str] = None) -> Dict[str, Any]:
    payload: Dict[str, Any] = {}
    if config_file:
        payload["configFile"] = config_file
    return client.send_command("ssh_remote_hosts", payload)

def ssh_remote_ls(host: str, path: Optional[str] = None, config_file: Optional[str] = None) -> Dict[str, Any]:
    payload: Dict[str, Any] = {"host": host}
    if path:
        payload["path"] = path
    if config_file:
        payload["configFile"] = config_file
    return client.send_command("ssh_remote_ls", payload)

def ssh_remote_sync(host: str, remote_path: str, local_path: Optional[str] = None, config_file: Optional[str] = None) -> Dict[str, Any]:
    payload: Dict[str, Any] = {"host": host, "remotePath": remote_path}
    if local_path:
        payload["localPath"] = local_path
    if config_file:
        payload["configFile"] = config_file
    return client.send_command("ssh_remote_sync", payload)

def ssh_remote_push(local_path: str, host: Optional[str] = None, remote_path: Optional[str] = None) -> Dict[str, Any]:
    payload: Dict[str, Any] = {"localPath": local_path}
    if host:
        payload["host"] = host
    if remote_path:
        payload["remotePath"] = remote_path
    return client.send_command("ssh_remote_push", payload)
