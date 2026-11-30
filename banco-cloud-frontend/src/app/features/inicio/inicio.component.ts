import { Component } from '@angular/core';
import { KeycloakService } from 'keycloak-angular';

@Component({
  selector: 'app-inicio',
  standalone: true,
  imports: [],
  templateUrl: './inicio.component.html',
  styles: [`

    :host {
      display: block;
      width: 100%;
    }

    .hero {
      min-height: 75vh;
      display: flex;
      justify-content: center;
      align-items: center;
      padding: 3rem 1.5rem;
      text-align: center;
      background: #f4f7fc;
      box-sizing: border-box;
    }

    .hero-content {
      max-width: 750px;
      margin: 0 auto;
    }

    .badge {
      display: inline-block;
      color: #2f6fed;
      font-size: 0.85rem;
      font-weight: 700;
      letter-spacing: 3px;
      margin-bottom: 1rem;
    }

    h1 {
      color: #10233f;
      font-size: clamp(2rem, 5vw, 3.5rem);
      margin-bottom: 1.2rem;
    }

    .subtitle {
      color: #53657d;
      font-size: 1.15rem;
      line-height: 1.8;
      margin-bottom: 2rem;
    }

    .login-button {
      background: #2f6fed;
      color: white;
      border: none;
      padding: 0.85rem 2rem;
      border-radius: 0.5rem;
      cursor: pointer;
      font-size: 1rem;
      font-weight: 600;
      transition: background 0.2s ease;
    }

    .login-button:hover {
      background: #1d54c7;
    }

    .login-button:focus-visible {
      outline: 3px solid #10233f;
      outline-offset: 3px;
    }

    .security-text {
      color: #718096;
      font-size: 0.85rem;
      margin-top: 1.5rem;
    }

  `]
})
export class InicioComponent {

  constructor(
    private keycloak: KeycloakService
  ) {}

  async estaLogueado(): Promise<boolean> {
    return await this.keycloak.isLoggedIn();
  }

  async login(): Promise<void> {
    try {
      await this.keycloak.login();
    } catch (error) {
      console.error(
        'Error al iniciar sesión con Keycloak:',
        error
      );
    }
  }
}