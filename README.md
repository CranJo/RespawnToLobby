
<div align="center">
  <table border="0">
    <tr>
      <td width="75%">
        <h1>✨ RespawnToLobby</h1>
        <p><i>The modern, high-performance bridge for cross-server respawns.</i></p>
        <p>Automatically redirect your community back to the heart of your network with seamless Velocity and Paper integration.</p>
      </td>
      <td width="25%" align="right">
        <img src=".github/assets/logo.png" width="160px" alt="Plugin Logo" />
      </td>
    </tr>
  </table>
</div>

---

## 📖 Description
Stop creating "Lobby Worlds" inside your survival servers. **RespawnToLobby** creates a bridge between your survival backend server and your lobby backend. By utilizing an intelligent batch-queue system, it processes players the moment they click respawn, ensuring they are moved across the network efficiently and reliably. It's the cleanest way to manage a high-traffic network without cluttering your game worlds, allowing for a better-looking, dedicated lobby server.

## 📥 Installation

### 1. Proxy Setup (Velocity)
* Download the **Velocity** JAR from the [Releases](../../releases) section.
* Drop it into your proxy's `/plugins` folder and restart.
* Configure your database settings in `config.toml`.

### 2. Game Server Setup (Paper)
-   Download the **Paper** JAR and add it to all sub-servers.
    
-   **Database Setup:** Setup a **MySQL database** in the `config.yml`. All Paper servers must share this database to coordinate respawns.
    
-   **Server Identification:** Configure the `config.yml` on **each** individual server to identify its role:
    

YAML

```
# IMPORTANT: Set this differently for each server!
# Example: "survival", "lobby", or "duels"
server-name-override: "lobby"

# Name of your lobby server (must match the override name used on the lobby!)
lobby-name: "lobby"

# List the servers that should send players to the lobby upon death.
# Must match their 'server-name-override' exactly!
survival-servers:
  - "survival"
  - "duels"

```

-   **Final Step:** On your Lobby server, stand at the spawn point and use `/setlobbyspawn`.

## 🛠 Usage
* `/setlobbyspawn` - Sets the location where players will respawn.

---

<p align="center">
  Released under a <b>Custom Source-Available License</b>.<br>
  Free for private use and modification. Redistribution or commercial use is prohibited.<br>
  Check the <a href="LICENSE">LICENSE</a> file for full details.
</p>