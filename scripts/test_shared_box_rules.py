"""Run against the isolated ShareBox Auth and Realtime Database emulators."""

import json
from urllib.error import HTTPError
from urllib.parse import urlencode
from urllib.request import Request, urlopen
from uuid import uuid4

AUTH = "http://127.0.0.1:9199"
DATABASE = "http://127.0.0.1:9190"
PROJECT = "demo-sharebox-default-rtdb"
STAMP = {".sv": "timestamp"}


def request(url, method, value=None):
    body = None if method == "GET" else json.dumps(value).encode()
    with urlopen(Request(url, body, {"Content-Type": "application/json"}, method=method), timeout=10) as result:
        return json.load(result)


def account():
    return request(f"{AUTH}/identitytoolkit.googleapis.com/v1/accounts:signUp?key=demo", "POST", {
        "email": f"{uuid4().hex}@example.com",
        "password": uuid4().hex,
        "returnSecureToken": True,
    })


def db(account, path, method="GET", value=None, expected=200, **query):
    params = {"ns": PROJECT, **query}
    if account:
        params["auth"] = account["idToken"]
    url = f"{DATABASE}/{path}.json?{urlencode(params)}"
    try:
        result = request(url, method, value)
    except HTTPError as failure:
        assert failure.code == expected, (method, path, failure.code, failure.read())
        return None
    assert expected == 200, (method, path, "unexpectedly allowed")
    return result


def main():
    owner, member, outsider = account(), account(), account()
    owner_id, member_id = owner["localId"], member["localId"]
    box_id = uuid4().hex
    box = f"sharedBoxes/{owner_id}/{box_id}"
    member_path = f"{box}/members/{member_id}"
    invitation = f"sharedBoxInbox/{member_id}/{owner_id}/{box_id}"
    posts = f"{box}/posts"
    post = f"{posts}/test"
    comments = f"{box}/comments/test"
    page = {"orderBy": '"created"', "limitToLast": 20}
    comment_page = {"orderBy": '"created"', "limitToLast": 100}

    db(owner, "", "PATCH", {
        f"{box}/title": "Private test box",
        f"sharedBoxInbox/{owner_id}/{owner_id}/{box_id}": True,
    })
    item = {"kind": "note", "title": "Note", "text": "Hello", "created": STAMP}
    db(owner, post, "PUT", item)
    photo = {"kind": "photo", "title": "Photo", "text": "", "attachment": "AA==", "created": STAMP}
    db(owner, f"{posts}/photo", "PUT", photo)
    db(owner, f"{posts}/bare", "PUT", {key: val for key, val in photo.items() if key != "attachment"}, expected=401)
    db(owner, f"{posts}/large", "PUT", {**photo, "attachment": "A" * 699053}, expected=401)
    db(member, posts, expected=401, **page)
    db(member, member_path, "PUT", True, expected=401)
    db(None, posts, expected=401, **page)
    db(owner, "", "PATCH", {member_path: True, invitation: True})
    assert db(member, f"sharedBoxInbox/{member_id}")[owner_id][box_id]
    assert db(member, f"{box}/title") == "Private test box"
    feed = db(member, posts, **page)
    assert feed["test"]["text"] == "Hello"
    assert feed["photo"]["attachment"] == "AA=="
    db(member, posts, expected=401)
    db(member, posts, expected=401, orderBy='"created"')
    db(member, f"{posts}/other", "PUT", item, expected=401)
    db(outsider, f"sharedBoxInbox/{member_id}", expected=401)
    db(outsider, posts, expected=401, **page)

    comment = {"uid": member_id, "author": "Member", "text": "Nice!", "created": STAMP}
    db(member, f"{comments}/one", "PUT", comment)
    assert db(owner, comments, **comment_page)["one"]["uid"] == member_id
    db(member, f"{comments}/forged", "PUT", {**comment, "uid": owner_id}, expected=401)
    db(member, f"{box}/comments/missing/one", "PUT", comment, expected=401)
    db(outsider, f"{comments}/outsider", "PUT", comment, expected=401)
    db(owner, "", "PATCH", {member_path: None, invitation: None})
    assert db(member, f"sharedBoxInbox/{member_id}") is None
    db(member, posts, expected=401, **page)
    db(member, comments, expected=401, **comment_page)
    db(member, f"{comments}/revoked", "PUT", comment, expected=401)
    assert db(owner, posts, **page)["test"]["text"] == "Hello"
    print("Shared Box rules passed for owner, invited member, outsider, and revoked member.")


if __name__ == "__main__":
    main()
