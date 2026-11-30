import { ComponentFixture, TestBed } from '@angular/core/testing';
import { KeycloakService } from 'keycloak-angular';
import { InicioComponent } from './inicio.component';

describe('InicioComponent', () => {
  let fixture: ComponentFixture<InicioComponent>;
  let keycloakService: jasmine.SpyObj<KeycloakService>;

  beforeEach(async () => {
    keycloakService = jasmine.createSpyObj<KeycloakService>(
      'KeycloakService',
      ['login']
    );
    keycloakService.login.and.resolveTo();

    await TestBed.configureTestingModule({
      imports: [InicioComponent],
      providers: [
        { provide: KeycloakService, useValue: keycloakService }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(InicioComponent);
    fixture.detectChanges();
  });

  it('renders the welcome content and login button', () => {
    expect(fixture.nativeElement.querySelector('h1')?.textContent?.trim())
      .toBe('Sistema Pedidos360');
    expect(fixture.nativeElement.querySelector('.login-button')?.textContent)
      .toContain('Iniciar sesión');
  });

  it('starts Keycloak login when the login button is clicked', async () => {
    const button: HTMLButtonElement = fixture.nativeElement.querySelector('.login-button');
    button.click();
    await fixture.whenStable();

    expect(keycloakService.login).toHaveBeenCalled();
  });
});
