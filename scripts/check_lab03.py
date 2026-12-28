#!/usr/bin/env python3
"""Run the Lab 03 HTTP checks against an app using a disposable PostgreSQL database."""

import argparse
import json
import subprocess
from urllib.error import HTTPError
from urllib.parse import urlencode, urlsplit
from urllib.request import Request, urlopen

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--url", default="http://localhost:8080")
parser.add_argument("--postgres-container", required=True)
parser.add_argument("--db-user", default="lab03")
parser.add_argument("--db-name", default="home_repair_service")
args = parser.parse_args()
checks = 0


def request(method, path, expected, body=None, *, raw=None, content_type="application/json", field=None):
    global checks
    data = raw.encode() if raw is not None else None if body is None else json.dumps(body).encode()
    headers = {"Content-Type": content_type} if data is not None else {}
    req = Request(args.url.rstrip("/") + "/api" + path, data=data, headers=headers, method=method)
    try:
        response = urlopen(req, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        payload = response.read()
        assert response.status == expected, (method, path, expected, response.status, payload)
    result = json.loads(payload)
    if expected >= 400:
        assert set(result) == {"status", "message", "path", "errors"}, result
        assert result["status"] == expected and result["path"] == "/api" + urlsplit(path).path, result
        assert isinstance(result["message"], str) and result["message"], result
        assert isinstance(result["errors"], dict), result
        if field:
            assert any(key == field or key.startswith(field + "[") for key in result["errors"]), result
    checks += 1
    return result


def assert_page(path, ids, total, *, page=0, size=10, first=True, last=True):
    result = request("GET", path, 200)
    assert [item["id"] for item in result.pop("content")] == ids, result
    assert result == {
        "page": page,
        "size": size,
        "totalElements": total,
        "totalPages": (total + size - 1) // size,
        "first": first,
        "last": last,
    }, result


def tagged(path, tag):
    return path + "?" + urlencode({"tag": tag})


def sql(statement):
    subprocess.run(
        ["docker", "exec", "-i", args.postgres_container, "psql", "-X", "-v", "ON_ERROR_STOP=1",
         "-U", args.db_user, "-d", args.db_name],
        input=statement, text=True, check=True, stdout=subprocess.DEVNULL,
    )


assert_page("/profiles", [], 0)
assert_page("/listings", [], 0)
assert_page("/profiles?page=4", [], 0, page=4)
assert_page("/listings/search?tag=plumbing", [], 0)
assert_page("/profiles/search?tag=plumbing", [], 0)

profile = {"name": "  Sam Patel  ", "email": "SAM@example.test",
           "description": "  Customer in North District  ", "tags": [" Plumbing ", "PLUMBING"]}
owner = request("POST", "/profiles", 201, profile)
owner_id = owner["id"]
p = f"/profiles/{owner_id}"
assert owner == {"id": owner_id, "name": "Sam Patel", "description": "Customer in North District",
                 "email": "sam@example.test", "tags": owner["tags"]}
assert set(owner["tags"]) == {"Plumbing", "PLUMBING"}
second = request("POST", "/profiles", 201, dict(profile, email="second@example.test", tags=["plumbing"]))
other = request("POST", "/profiles", 201, dict(profile, email="other@example.test", tags=[]))
by_owner = f"/listings/by-owner/{owner_id}"
assert_page(by_owner, [], 0)

listing = {"title": "  Leaking tap  ", "description": "  Tap leaks at the base  ",
           "tags": [" plumbing ", "PLUMBING"], "ownerId": owner_id}
first_listing = request("POST", "/listings", 201, listing)
listing_id = first_listing["id"]
l = f"/listings/{listing_id}"
assert first_listing["title"] == "Leaking tap" and first_listing["description"] == "Tap leaks at the base"
assert set(first_listing["tags"]) == {"plumbing", "PLUMBING"}
second_listing = request("POST", "/listings", 201, dict(listing, tags=["plumbing"]))
third_listing = request("POST", "/listings", 201, dict(listing, tags=["electrical"], ownerId=other["id"]))

for path, ids in [
    ("/profiles", [owner_id, second["id"], other["id"]]),
    ("/listings", [listing_id, second_listing["id"], third_listing["id"]]),
    (tagged("/profiles/search", "  pLuMbInG  "), [owner_id, second["id"]]),
    (tagged("/listings/search", "  pLuMbInG  "), [listing_id, second_listing["id"]]),
    (by_owner, [listing_id, second_listing["id"]]),
]:
    separator = "&" if "?" in path else "?"
    assert_page(path, ids, len(ids))
    assert_page(path + separator + "size=1", ids[:1], len(ids), size=1, last=False)
    assert_page(path + separator + "page=1&size=1", ids[1:2], len(ids),
                page=1, size=1, first=False, last=len(ids) == 2)
    assert_page(path + separator + "page=20&size=1", [], len(ids), page=20, size=1, first=False)
    request("GET", path + separator + "page=-1", 400, field="page")
    request("GET", path + separator + "size=0", 400, field="size")

assert_page("/profiles?page=2147483647&size=100", [], 3, page=2147483647, size=100, first=False)
assert_page("/profiles/search?tag=plumb", [], 0)
assert_page("/listings/search?tag=plumb", [], 0)
request("GET", "/listings?size=101", 400, field="size")
request("GET", "/profiles?page=one", 400, field="page")
request("GET", "/listings?size=1.5", 400, field="size")

for path in ["/profiles/search", "/listings/search"]:
    request("GET", path, 400, field="tag")
    request("GET", tagged(path, "   "), 400, field="tag")
    request("GET", tagged(path, "t" * 41), 400, field="tag")

missing = 9223372036854775807
for path in ["/profiles", "/listings"]:
    for invalid_id in ["0", "-1", "abc"]:
        request("GET", f"{path}/{invalid_id}", 400, field="id")
    request("GET", f"{path}/{missing}", 404)
    request("PATCH", f"{path}/{missing}", 404, {})
request("PUT", "/profiles/0", 400, profile, field="id")
request("PATCH", "/listings/-1", 400, {}, field="id")
request("GET", "/listings/by-owner/0", 400, field="ownerId")
request("GET", f"/listings/by-owner/{missing}", 404)
request("POST", "/listings", 404, dict(listing, ownerId=missing))
request("PATCH", l, 404, {"ownerId": missing})

for collection, path, valid, title in [
    ("/profiles", p, profile, "name"),
    ("/listings", l, listing, "title"),
]:
    request("POST", collection, 400, {}, field=title)
    request("POST", collection, 400, dict(valid, **{title: "a" * 101}), field=title)
    request("PUT", path, 400, {title: "Complete replacement"}, field="description")
    request("PUT", path, 400, dict(valid, description="x" * 1001), field="description")
    request("PATCH", path, 400, {title: " x "}, field=title)
    request("PATCH", path, 400, {"description": " x y "}, field="description")
    for field in valid:
        request("PATCH", path, 400, {field: None}, field=field)
    for tags in [[" "], [None], ["x" * 41], ["same"] * 11, [1], "plumbing"]:
        request("PATCH", path, 400, {"tags": tags}, field="tags")
    request("POST", collection, 400, raw="{")
    request("POST", collection, 400, raw=json.dumps(valid) + "{}")
    request("PATCH", path, 400, raw="null")
    request("PATCH", path, 400, {title: 42}, field=title)
    request("POST", collection, 415, raw="plain text", content_type="text/plain")
    request("DELETE", path, 405)

request("POST", "/profiles", 400, dict(profile, email="invalid"), field="email")
request("PATCH", p, 400, {"email": ""}, field="email")
request("POST", "/profiles", 409, dict(profile, email="sAm@example.test"))
request("PATCH", p, 409, {"name": "Must roll back", "email": "SECOND@example.test"})
for invalid_owner in [0, -1, "1", True, 1.5]:
    request("POST", "/listings", 400, dict(listing, ownerId=invalid_owner), field="ownerId")

assert request("GET", p, 200) == request("PATCH", p, 200, {}) == owner
assert request("GET", l, 200) == request("PATCH", l, 200, {}) == first_listing
assert request("PATCH", p, 200, {"tags": []}) == dict(owner, tags=[])
assert request("PATCH", l, 200, {"tags": []}) == dict(first_listing, tags=[])
assert request("PUT", p, 200, dict(profile, name="Updated Customer", tags=[]))["name"] == "Updated Customer"
assert request("PUT", l, 200, dict(listing, title="Updated request", tags=[], ownerId=other["id"]))["ownerId"] == other["id"]
assert_page(by_owner, [second_listing["id"]], 1)

sql("""
CREATE FUNCTION lab03_fail_write() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'simulated database failure';
END;
$$;
CREATE TRIGGER lab03_fail_write BEFORE INSERT ON customer_profile
FOR EACH ROW WHEN (NEW.email = 'fault@example.test') EXECUTE FUNCTION lab03_fail_write();
""")
try:
    failure = request("POST", "/profiles", 500, dict(profile, email="fault@example.test"))
    assert failure["message"] == "Internal server error" and failure["errors"] == {}, failure
    assert_page("/profiles", [owner_id, second["id"], other["id"]], 3)
finally:
    sql("DROP TRIGGER lab03_fail_write ON customer_profile; DROP FUNCTION lab03_fail_write();")

print(f"Passed {checks} Lab 03 HTTP checks.")
