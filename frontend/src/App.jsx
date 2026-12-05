import { useState, useEffect } from "react";
import {
  login,
  getProfiles,
  createProfile,
  deleteProfile,
  addDroitToProfile,
  removeDroitFromProfile,
  getDroits,
  createDroit,
  deleteDroit,
  getUtilisateurs,
  createUtilisateur,
  deleteUtilisateur,
  assignProfileToUtilisateur,
  removeProfileFromUtilisateur,
} from "./api";

function App() {
  const [token, setToken] = useState(localStorage.getItem("token"));
  const [currentUser, setCurrentUser] = useState(localStorage.getItem("username") || "");
  const [authorities, setAuthorities] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("authorities") || "[]");
    } catch {
      return [];
    }
  });

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  const canReadProfile =
    authorities.includes("ROLE_ADMIN") ||
    authorities.includes("READ_PROFILE") ||
    authorities.includes("WRITE_PROFILE");
  const canWrite =
    authorities.includes("ROLE_ADMIN") || authorities.includes("WRITE_PROFILE");
  const canDeleteUser =
    authorities.includes("ROLE_ADMIN") || authorities.includes("DELETE_USER");

  const [tab, setTab] = useState(canReadProfile ? "profiles" : "droits");

  const [profiles, setProfiles] = useState([]);
  const [droits, setDroits] = useState([]);
  const [users, setUsers] = useState([]);

  const [newProfile, setNewProfile] = useState({ nom: "", description: "" });
  const [newDroit, setNewDroit] = useState({ nom: "", description: "" });
  const [newUser, setNewUser] = useState({ username: "", email: "", password: "" });

  const loadData = async (allowProfiles = canReadProfile) => {
    try {
      const [p, d, u] = await Promise.all([
        allowProfiles ? getProfiles() : Promise.resolve([]),
        getDroits(),
        getUtilisateurs(),
      ]);
      setProfiles(p);
      setDroits(d);
      setUsers(u);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    if (token) {
      if (!canReadProfile && tab === "profiles") {
        setTab("droits");
      }
      loadData(canReadProfile);
    }
  }, [token, canReadProfile]);

  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const data = await login(username, password);
      const auths = data.authorities || [];
      localStorage.setItem("token", data.token);
      localStorage.setItem("username", data.username);
      localStorage.setItem("authorities", JSON.stringify(auths));
      setToken(data.token);
      setCurrentUser(data.username);
      setAuthorities(auths);
      const hasProfileRead =
        auths.includes("ROLE_ADMIN") ||
        auths.includes("READ_PROFILE") ||
        auths.includes("WRITE_PROFILE");
      setTab(hasProfileRead ? "profiles" : "droits");
    } catch (err) {
      setError(err.message);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("username");
    localStorage.removeItem("authorities");
    setToken(null);
    setCurrentUser("");
    setAuthorities([]);
  };

  if (!token) {
    return (
      <div className="login-wrapper">
        <div className="login-card">
          <h2>Connexion</h2>
          <form onSubmit={handleLogin} className="login-form">
            <input
              placeholder="Nom d'utilisateur (admin)"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
            />
            <input
              type="password"
              placeholder="Mot de passe (admin123)"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
            <button type="submit">Se connecter</button>
            {error && <p className="error-msg">{error}</p>}
          </form>
        </div>
      </div>
    );
  }

  return (
    <div className="dashboard">
      <div className="header">
        <div>
          <h2>Gestion des Profils, Droits & Utilisateurs</h2>
          <small style={{ color: "#94a3b8" }}>
            Connecté : <strong>{currentUser}</strong> ({authorities.join(", ") || "Lecture seule"})
          </small>
        </div>
        <button className="danger" onClick={handleLogout}>Déconnexion</button>
      </div>

      <div className="tabs">
        {canReadProfile && (
          <button
            className={tab === "profiles" ? "active-tab" : "secondary"}
            onClick={() => setTab("profiles")}
          >
            Profils (Jersey REST)
          </button>
        )}
        <button
          className={tab === "droits" ? "active-tab" : "secondary"}
          onClick={() => setTab("droits")}
        >
          Droits (Jersey REST)
        </button>
        <button
          className={tab === "users" ? "active-tab" : "secondary"}
          onClick={() => setTab("users")}
        >
          Utilisateurs (GraphQL)
        </button>
      </div>

      {tab === "profiles" && canReadProfile && (
        <div className="panel">
          <h3>Profils</h3>
          {canWrite && (
            <form
              className="inline-form"
              onSubmit={async (e) => {
                e.preventDefault();
                await createProfile(newProfile);
                setNewProfile({ nom: "", description: "" });
                loadData();
              }}
            >
              <input
                placeholder="Nom (ex: ROLE_USER)"
                value={newProfile.nom}
                onChange={(e) => setNewProfile({ ...newProfile, nom: e.target.value })}
                required
              />
              <input
                placeholder="Description"
                value={newProfile.description}
                onChange={(e) => setNewProfile({ ...newProfile, description: e.target.value })}
              />
              <button type="submit">Ajouter</button>
            </form>
          )}

          <ul className="item-list">
            {profiles.map((p) => (
              <li key={p.id} className="item-card">
                <div className="item-top">
                  <div>
                    <strong>{p.nom}</strong> — {p.description}
                  </div>
                  {canWrite && (
                    <button
                      className="danger"
                      onClick={async () => { await deleteProfile(p.id); loadData(); }}
                    >
                      Supprimer le profil
                    </button>
                  )}
                </div>
                <div>
                  {p.droits?.length
                    ? p.droits.map((d) => (
                        <span key={d.id} className="badge">
                          {d.nom}
                          {canWrite && (
                            <button
                              className="badge-remove"
                              title="Retirer ce droit"
                              onClick={async () => {
                                await removeDroitFromProfile(p.id, d.id);
                                loadData();
                              }}
                            >
                              ×
                            </button>
                          )}
                        </span>
                      ))
                    : "Aucun droit"}
                </div>
                {canWrite && (
                  <select
                    value=""
                    onChange={async (e) => {
                      if (e.target.value) {
                        await addDroitToProfile(p.id, e.target.value);
                        loadData();
                      }
                    }}
                  >
                    <option value="">+ Ajouter un droit...</option>
                    {droits.map((d) => (
                      <option key={d.id} value={d.id}>{d.nom}</option>
                    ))}
                  </select>
                )}
              </li>
            ))}
          </ul>
        </div>
      )}

      {tab === "droits" && (
        <div className="panel">
          <h3>Droits</h3>
          {canWrite && (
            <form
              className="inline-form"
              onSubmit={async (e) => {
                e.preventDefault();
                await createDroit(newDroit);
                setNewDroit({ nom: "", description: "" });
                loadData();
              }}
            >
              <input
                placeholder="Nom (ex: DELETE_USER)"
                value={newDroit.nom}
                onChange={(e) => setNewDroit({ ...newDroit, nom: e.target.value })}
                required
              />
              <input
                placeholder="Description"
                value={newDroit.description}
                onChange={(e) => setNewDroit({ ...newDroit, description: e.target.value })}
              />
              <button type="submit">Ajouter</button>
            </form>
          )}

          <ul className="item-list">
            {droits.map((d) => (
              <li key={d.id} className="item-card">
                <div className="item-top">
                  <div>
                    <strong>{d.nom}</strong> — {d.description}
                  </div>
                  {canWrite && (
                    <button
                      className="danger"
                      onClick={async () => { await deleteDroit(d.id); loadData(); }}
                    >
                      Supprimer
                    </button>
                  )}
                </div>
              </li>
            ))}
          </ul>
        </div>
      )}

      {tab === "users" && (
        <div className="panel">
          <h3>Utilisateurs (GraphQL)</h3>
          {canWrite && (
            <form
              className="inline-form"
              onSubmit={async (e) => {
                e.preventDefault();
                await createUtilisateur(newUser);
                setNewUser({ username: "", email: "", password: "" });
                loadData();
              }}
            >
              <input
                placeholder="Username"
                value={newUser.username}
                onChange={(e) => setNewUser({ ...newUser, username: e.target.value })}
                required
              />
              <input
                type="email"
                placeholder="Email"
                value={newUser.email}
                onChange={(e) => setNewUser({ ...newUser, email: e.target.value })}
                required
              />
              <input
                type="password"
                placeholder="Password"
                value={newUser.password}
                onChange={(e) => setNewUser({ ...newUser, password: e.target.value })}
                required
              />
              <button type="submit">Créer</button>
            </form>
          )}

          <ul className="item-list">
            {users.map((u) => (
              <li key={u.id} className="item-card">
                <div className="item-top">
                  <div>
                    <strong>{u.username}</strong> ({u.email})
                  </div>
                  {canDeleteUser && (
                    <button
                      className="danger"
                      onClick={async () => { await deleteUtilisateur(u.id); loadData(); }}
                    >
                      Supprimer
                    </button>
                  )}
                </div>
                <div>
                  {u.profiles?.length
                    ? u.profiles.map((p) => (
                        <span key={p.id} className="badge">
                          {p.nom}
                          {canWrite && (
                            <button
                              className="badge-remove"
                              title="Retirer ce profil"
                              onClick={async () => {
                                await removeProfileFromUtilisateur(u.id, p.id);
                                loadData();
                              }}
                            >
                              ×
                            </button>
                          )}
                        </span>
                      ))
                    : "Aucun profil"}
                </div>
                {canWrite && (
                  <select
                    value=""
                    onChange={async (e) => {
                      if (e.target.value) {
                        await assignProfileToUtilisateur(u.id, e.target.value);
                        loadData();
                      }
                    }}
                  >
                    <option value="">+ Assigner un profil...</option>
                    {profiles.map((p) => (
                      <option key={p.id} value={p.id}>{p.nom}</option>
                    ))}
                  </select>
                )}
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}

export default App;
