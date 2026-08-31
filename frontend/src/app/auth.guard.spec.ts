import { vi, type Mocked } from 'vitest';
import { RouterTestingHarness } from '@angular/router/testing';
import { provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { Component } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { authGuard } from './auth.guard';
import { UserService } from './services/user.service';

@Component({ template: '<h1>Page protégée</h1>', standalone: true })
class Protected {}

@Component({ template: '<h1>Page login</h1>', standalone: true })
class Login {}

describe('authGuard', () => {
  let userService: Mocked<UserService>;
  let harness: RouterTestingHarness;
  // mock UserService (is loggedin uniqmt)
  async function setup(isLoggedIn: boolean) {
    userService = {
      isLoggedIn: vi.fn().mockReturnValue(isLoggedIn)
    } as unknown as Mocked<UserService>;

    TestBed.configureTestingModule({
      providers: [
        { provide: UserService, useValue: userService },
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'projects', component: Protected, canActivate: [authGuard] },
          { path: 'login',    component: Login },
        ])
      ]
    });

    harness = await RouterTestingHarness.create(); // instance routeur angular
  }

  it('should allow navigation when user is logged in', async () => {
    await setup(true);
    await harness.navigateByUrl('/projects', Protected);
    expect(harness.routeNativeElement?.textContent).toContain('Page protégée');
  });

  it('should redirect to login when user is not logged in', async () => {
    await setup(false);
    await harness.navigateByUrl('/projects', Login);
    expect(harness.routeNativeElement?.textContent).toContain('Page login');
  });
});