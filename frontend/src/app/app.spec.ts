import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes)]
    }).compileComponents();
  });

  it('should create', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should not show navbar on login page', () => {
    const fixture = TestBed.createComponent(App);
    fixture.componentInstance.isLoginPage = false;
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('nav')).toBeNull();
  });

  it('should show navbar when not on login page', () => {
    const fixture = TestBed.createComponent(App);
    fixture.componentInstance.isLoginPage = true;
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('nav')).toBeTruthy();
  });

  it('should show logout button when authenticated', () => {
    const fixture = TestBed.createComponent(App);
    fixture.componentInstance.isLoginPage = true;
    fixture.componentInstance.showLogout = true;
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.btn-logout')).toBeTruthy();
  });

  it('should not show logout button when not authenticated', () => {
    const fixture = TestBed.createComponent(App);
    fixture.componentInstance.isLoginPage = true;
    fixture.componentInstance.showLogout = false;
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.btn-logout')).toBeNull();
  });

  it('should display username when logged in', () => {
    const fixture = TestBed.createComponent(App);
    fixture.componentInstance.isLoginPage = true;
    fixture.componentInstance.currentUsername.set('alice');
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('nav').textContent).toContain('alice');
  });
});