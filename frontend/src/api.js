const API_URL = "http://localhost:8080/api";
const GRAPHQL_URL = "http://localhost:8080/graphql";

const getHeaders = () => {
  const token = localStorage.getItem("token");
  return {
    "Content-Type": "application/json",
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
};

// Auth (Jersey REST)
export async function login(username, password) {
  const res = await fetch(`${API_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username, password }),
  });
  if (!res.ok) throw new Error("Identifiants invalides");
  return res.json();
}

// Profiles (Jersey REST)
export async function getProfiles() {
  const res = await fetch(`${API_URL}/profiles`, { headers: getHeaders() });
  return res.json();
}

export async function createProfile(profile) {
  const res = await fetch(`${API_URL}/profiles`, {
    method: "POST",
    headers: getHeaders(),
    body: JSON.stringify(profile),
  });
  return res.json();
}

export async function deleteProfile(id) {
  await fetch(`${API_URL}/profiles/${id}`, {
    method: "DELETE",
    headers: getHeaders(),
  });
}

export async function addDroitToProfile(profileId, droitId) {
  const res = await fetch(`${API_URL}/profiles/${profileId}/droits/${droitId}`, {
    method: "POST",
    headers: getHeaders(),
  });
  return res.json();
}

// Droits (Jersey REST)
export async function getDroits() {
  const res = await fetch(`${API_URL}/droits`, { headers: getHeaders() });
  return res.json();
}

export async function createDroit(droit) {
  const res = await fetch(`${API_URL}/droits`, {
    method: "POST",
    headers: getHeaders(),
    body: JSON.stringify(droit),
  });
  return res.json();
}

export async function deleteDroit(id) {
  await fetch(`${API_URL}/droits/${id}`, {
    method: "DELETE",
    headers: getHeaders(),
  });
}

// Utilisateurs (GraphQL)
export async function graphqlRequest(query, variables = {}) {
  const res = await fetch(GRAPHQL_URL, {
    method: "POST",
    headers: getHeaders(),
    body: JSON.stringify({ query, variables }),
  });
  const json = await res.json();
  if (json.errors) throw new Error(json.errors[0].message);
  return json.data;
}

export async function getUtilisateurs() {
  const data = await graphqlRequest(`
    query {
      utilisateurs {
        id
        username
        email
        enabled
        profiles { id nom }
      }
    }
  `);
  return data.utilisateurs;
}

export async function createUtilisateur(input) {
  const data = await graphqlRequest(
    `
    mutation($input: UtilisateurInput!) {
      createUtilisateur(input: $input) {
        id username email enabled
      }
    }
    `,
    { input }
  );
  return data.createUtilisateur;
}

export async function deleteUtilisateur(id) {
  await graphqlRequest(
    `mutation($id: ID!) { deleteUtilisateur(id: $id) }`,
    { id }
  );
}

export async function assignProfileToUtilisateur(utilisateurId, profileId) {
  const data = await graphqlRequest(
    `
    mutation($utilisateurId: ID!, $profileId: ID!) {
      assignProfileToUtilisateur(utilisateurId: $utilisateurId, profileId: $profileId) {
        id username profiles { id nom }
      }
    }
    `,
    { utilisateurId, profileId }
  );
  return data.assignProfileToUtilisateur;
}

export async function removeDroitFromProfile(profileId, droitId) {
  const res = await fetch(`${API_URL}/profiles/${profileId}/droits/${droitId}`, {
    method: "DELETE",
    headers: getHeaders(),
  });
  return res.json();
}

export async function removeProfileFromUtilisateur(utilisateurId, profileId) {
  const data = await graphqlRequest(
    `
    mutation($utilisateurId: ID!, $profileId: ID!) {
      removeProfileFromUtilisateur(utilisateurId: $utilisateurId, profileId: $profileId) {
        id username profiles { id nom }
      }
    }
    `,
    { utilisateurId, profileId }
  );
  return data.removeProfileFromUtilisateur;
}
