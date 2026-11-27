# Galleria Keycloak Email Validator

Galleria Farms fork of [Tknika/keycloak-email-domain-validator](https://github.com/Tknika/keycloak-email-domain-validator).

## Galleria-Specific Changes

### 1. Artifact Renamed
- **GroupId:** `com.galleria.keycloak`
- **ArtifactId:** `galleria-keycloak-email-validator`
- **Version:** `1.0.0-galleria`

### 2. Role Assignment Listener
Automatically assigns the `consulta` (read-only) role to users after email verification.

**Provider ID:** `galleria-role-assignment`

**Behavior:**
- Triggers on `VERIFY_EMAIL` event.
- Assigns realm role `consulta` if not already present.
- Logs assignment for audit trail.
- Fail-safe: missing role logs warning, does not block verification.

### 3. Domain Validation
Configured to accept only `@galleriafarms.com` (exact match, case-insensitive).

## Installation on Keycloak 26.0.5

### Build

```bash
docker compose run --rm maven clean package
```

Artifact: `target/galleria-keycloak-email-validator-1.0.0-galleria.jar`

### Deploy to Keycloak

```bash
# Copy to both nodes
scp target/galleria-keycloak-email-validator-1.0.0-galleria.jar rrincon@redis01:/tmp/
scp target/galleria-keycloak-email-validator-1.0.0-galleria.jar rrincon@redis02:/tmp/

# On each node
sudo cp /tmp/galleria-keycloak-email-validator-1.0.0-galleria.jar /opt/keycloak/keycloak-26.0.5/providers/
sudo /opt/keycloak/keycloak-26.0.5/bin/kc.sh build
sudo systemctl restart keycloak
```

### Configure Realm `galleria`

1. **Create role `consulta`:**
```bash
K=/opt/keycloak/keycloak-26.0.5/bin/kcadm.sh
$K create roles -r galleria -s name=consulta -s description="Read-only access"
```

2. **Enable event listener:**
Realm Settings → Events → Event Listeners → Add `galleria-role-assignment`

3. **Configure email domain validator:**
Realm Settings → User Profile → email attribute → Validations → Add `email-domain-whitelist`

Config:
```
allowed-domains: galleriafarms.com
```

4. **Enable self-registration:**
Realm Settings → Login → User registration: ON
Realm Settings → Login → Verify email: ON

## Testing

```bash
docker compose run --rm maven test
```

### Manual Test

1. Register with `user@galleriafarms.com` → should succeed + receive `consulta`.
2. Register with `user@gmail.com` → should fail (domain not allowed).
3. Register with `user@mail.galleriafarms.com` → should fail (subdomain).

## Upstream Sync

```bash
git fetch upstream
git merge upstream/main
```

## License

Apache License 2.0 (inherited from upstream)

## Maintainer

Galleria Farms Infrastructure Team

## Admin exemption (2026-11-27)

The `email-domain-whitelist` validator does not apply to the Admin Console /
Admin API (`UserProfileContext.USER_API`), so an administrator can create users
outside the allowed domains (e.g. an external `@gmail.com` collaborator).
Self-registration, account console and update-profile stay restricted. A user
whose stored email is already outside the list can keep it unchanged, but
cannot change it to another non-allowed address.

Deploy: copy the JAR to `providers/` on both nodes, run `kc.sh build` with the
service environment (`systemd-run -p EnvironmentFile=/opt/keycloak/.env`), and
restart `keycloak` one node at a time.
