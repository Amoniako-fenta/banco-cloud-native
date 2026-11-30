import {
  APP_INITIALIZER,
  ApplicationConfig,
  importProvidersFrom,
  provideZoneChangeDetection
} from '@angular/core';

import { provideRouter } from '@angular/router';

import {
  HTTP_INTERCEPTORS,
  provideHttpClient,
  withInterceptorsFromDi
} from '@angular/common/http';

import {
  KeycloakAngularModule,
  KeycloakBearerInterceptor,
  KeycloakService
} from 'keycloak-angular';

import { routes } from './app.routes';
import { environment } from '../environments/environment';


function initializeKeycloak(keycloak: KeycloakService) {

  return () => {

    return keycloak.init({

      config: {
        url: environment.keycloak.url,
        realm: environment.keycloak.realm,
        clientId: environment.keycloak.clientId
      },

      initOptions: {

        // Comprueba si existe una sesión iniciada.
        // No obliga a iniciar sesión para entrar al inicio.
        onLoad: 'check-sso',

        // Desactiva el iframe de supervisión de sesión.
        checkLoginIframe: false,

        // Mantiene la protección PKCE.
        pkceMethod: 'S256'

      },

      // No adjuntar token en solicitudes OPTIONS.
      shouldAddToken: (request) =>
        request.method !== 'OPTIONS'

    });

  };
}


export const appConfig: ApplicationConfig = {

  providers: [

    provideZoneChangeDetection({
      eventCoalescing: true
    }),

    provideRouter(routes),

    provideHttpClient(
      withInterceptorsFromDi()
    ),

    importProvidersFrom(
      KeycloakAngularModule
    ),

    {
      provide: HTTP_INTERCEPTORS,
      useClass: KeycloakBearerInterceptor,
      multi: true
    },

    {
      provide: APP_INITIALIZER,
      useFactory: initializeKeycloak,
      multi: true,
      deps: [KeycloakService]
    }

  ]

};