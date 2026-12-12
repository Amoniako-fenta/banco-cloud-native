export const environment = {
  production: true,
  // Reemplazar por la URL real de AWS API Gateway, incluyendo /api.
  apiUrl: 'https://TU_API_ID.execute-api.TU_REGION.amazonaws.com/api',
  keycloak: {
    // Keycloak 26 usa la raíz del servidor salvo que KC_HTTP_RELATIVE_PATH=/auth esté configurado.
    url: 'https://TU_DOMINIO_KEYCLOAK',
    realm: 'banco-cloud',
    clientId: 'banco-cloud-frontend'
  }
};
