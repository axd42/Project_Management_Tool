import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { UserService } from './user.service';

describe('UserService', () => {
  let service: UserService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service  = TestBed.inject(UserService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should register a user', () => {
    service.register({ username: 'alice', email: 'alice@test.com', password: '123456' }).subscribe(user => {
      expect(user.username).toBe('alice');
    });
    const req = httpMock.expectOne('http://localhost:8080/api/users/register');
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, username: 'alice', email: 'alice@test.com' });
  });

  it('should login a user', () => {
    service.login({ email: 'alice@test.com', password: '123456' }).subscribe(user => {
      expect(user.email).toBe('alice@test.com');
    });
    const req = httpMock.expectOne('http://localhost:8080/api/users/login');
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, username: 'alice', email: 'alice@test.com' });
  });

  it('should store current user', () => {
    const user = { id: 1, username: 'alice', email: 'alice@test.com' };
    service.setCurrentUser(user);
    expect(service.getCurrentUser()).toEqual(user);
  });

  it('should return null when no user logged in', () => {
    localStorage.removeItem('currentUser');
    expect(service.getCurrentUser()).toBeNull();
  });

  it('should logout user', () => {
    service.setCurrentUser({ id: 1, username: 'alice', email: 'alice@test.com' });
    service.logout();
    expect(service.getCurrentUser()).toBeNull();
  });

  it('should return true when user is logged in', () => {
    service.setCurrentUser({ id: 1, username: 'alice', email: 'alice@test.com' });
    expect(service.isLoggedIn()).toBeTruthy();
  });

  it('should return false when user is not logged in', () => {
    localStorage.removeItem('currentUser');
    expect(service.isLoggedIn()).toBeFalsy();
  });
});