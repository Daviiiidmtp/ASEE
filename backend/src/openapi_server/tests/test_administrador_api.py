def test_admin_requiere_token(client):
    assert client.get("/api/users/all").status_code in (401, 403)
