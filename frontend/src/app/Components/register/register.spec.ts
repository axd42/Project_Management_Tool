import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { Register } from './register';

describe('Register', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Register],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'login',    component: Register },
          { path: 'register', component: Register }
        ])
      ]
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should create', () => {
    const fixture = TestBed.createComponent(Register);
    fixture.detectChanges();
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should have invalid form when empty', () => {
    const fixture = TestBed.createComponent(Register);
    expect(fixture.componentInstance.form.invalid).toBeTruthy();
  });

  it('should have valid form with correct values', () => {
    const fixture = TestBed.createComponent(Register);
    fixture.componentInstance.form.setValue({
      username: 'alice',
      email: 'alice@test.com',
      password: 'password123'
    });
    expect(fixture.componentInstance.form.valid).toBeTruthy();
  });

  it('should mark all touched on invalid submit', () => {
    const fixture = TestBed.createComponent(Register);
    fixture.componentInstance.onSubmit();
    expect(fixture.componentInstance.form.get('email')?.touched).toBeTruthy();
  });

  it('should show error message in template', () => {
    const fixture = TestBed.createComponent(Register);
    fixture.componentInstance.errorMessage = 'Email déjà utilisé.';
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.alert-danger').textContent).toContain('Email déjà utilisé.');
  });

  it('should disable button when loading', () => {
    const fixture = TestBed.createComponent(Register);
    fixture.componentInstance.loading = true;
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('button[type="submit"]').disabled).toBeTruthy();
  });

  it('should call register on valid submit', () => {
    const fixture = TestBed.createComponent(Register);
    fixture.componentInstance.form.setValue({
      username: 'alice',
      email: 'alice@test.com',
      password: 'password123'
    });
    fixture.componentInstance.onSubmit();
    const req = httpMock.expectOne('http://localhost:8080/api/users/register');
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, username: 'alice', email: 'alice@test.com' });
  });

  it('should set error on 400', () => {
    const fixture = TestBed.createComponent(Register);
    fixture.componentInstance.form.setValue({
      username: 'alice',
      email: 'alice@test.com',
      password: 'password123'
    });
    fixture.componentInstance.onSubmit();
    const req = httpMock.expectOne('http://localhost:8080/api/users/register');
    req.flush({}, { status: 400, statusText: 'Bad Request' });
    expect(fixture.componentInstance.errorMessage).toBe('Email déjà utilisé.');
  });
});