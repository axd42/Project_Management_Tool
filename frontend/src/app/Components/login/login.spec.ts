import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { Login } from './login';

describe('Login', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideHttpClient(), //client HTTP factice
        provideHttpClientTesting(),
        provideRouter([
          { path: 'projects', component: Login },
          { path: 'login',    component: Login }
        ])
      ]
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify()); //vérifier que tout est testé

  it('should create', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should have invalid form when empty', () => {
    const fixture = TestBed.createComponent(Login);
    expect(fixture.componentInstance.form.invalid).toBeTruthy();
  });

  it('should have valid form with correct values', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.componentInstance.form.setValue({ email: 'test@test.com', password: 'password123' });
    expect(fixture.componentInstance.form.valid).toBeTruthy();
  });

  it('should mark all touched on invalid submit', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.componentInstance.onSubmit();
    expect(fixture.componentInstance.form.get('email')?.touched).toBeTruthy();
  });

  it('should show error message in template', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.componentInstance.errorMessage = 'Email introuvable.';
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.alert-danger').textContent).toContain('Email introuvable.');
  });

  it('should disable button when loading', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.componentInstance.loading = true;
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('button[type="submit"]').disabled).toBeTruthy();
  });
  it('should show invalid email feedback', () => {
    const fixture = TestBed.createComponent(Login);
    const control = fixture.componentInstance.form.get('email');
    control?.markAsTouched();
    fixture.detectChanges();
    expect(fixture.componentInstance.isInvalid('email')).toBeTruthy();
  });

  it('should call login on valid submit', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.componentInstance.form.setValue({ email: 'test@test.com', password: 'password123' });
    fixture.componentInstance.onSubmit();
    const req = httpMock.expectOne('http://localhost:8080/api/users/login');
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, username: 'alice', email: 'test@test.com' });
  });

  it('should set error on 404', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.componentInstance.form.setValue({ email: 'test@test.com', password: 'password123' });
    fixture.componentInstance.onSubmit();
    const req = httpMock.expectOne('http://localhost:8080/api/users/login');
    req.flush({}, { status: 404, statusText: 'Not Found' });
    expect(fixture.componentInstance.errorMessage).toBe('Aucun compte trouvé avec cet email.');
  });

  it('should set error on 400', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.componentInstance.form.setValue({ email: 'test@test.com', password: 'password123' });
    fixture.componentInstance.onSubmit();
    const req = httpMock.expectOne('http://localhost:8080/api/users/login');
    req.flush({}, { status: 400, statusText: 'Bad Request' });
    expect(fixture.componentInstance.errorMessage).toBe('Mot de passe incorrect.');
  });
});