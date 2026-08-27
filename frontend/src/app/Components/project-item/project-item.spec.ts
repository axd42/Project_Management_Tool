import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { ActivatedRoute } from '@angular/router';
import { vi } from 'vitest';
import { ProjectItem } from './project-item';

const mockProject = { id: 1, name: 'Test', description: 'desc', startingDate: '2025-01-01' };
const mockMembers = [{ userId: 1, username: 'alice', email: 'alice@test.com', role: 'ADMIN' }];
const mockTasks = [{ id: 1, name: 'Task 1', status: 'TODO', priority: 'MEDIUM', projectId: 1, assignedUsers: [] }];

describe('ProjectItem', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProjectItem],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: { get: (k: string) => k === 'id' ? '1' : null } } }
        }
      ]
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  const flush = () => {
    httpMock.expectOne('http://localhost:8080/api/projects/1').flush(mockProject);
    httpMock.expectOne('http://localhost:8080/api/projects/1/members').flush(mockMembers);
    httpMock.expectOne('http://localhost:8080/api/tasks/project/1').flush(mockTasks);
  };

  it('should create', () => {
    const fixture = TestBed.createComponent(ProjectItem);
    fixture.detectChanges(); // déclenche ngOnInit
    flush();                 // répond aux appels HTTP
    fixture.detectChanges(); // ← re-render avec les données
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should set project signal after load', () => {
    const fixture = TestBed.createComponent(ProjectItem);
    fixture.detectChanges();
    flush();
    expect(fixture.componentInstance.project()).toEqual(mockProject as any);
  });

  it('should set members signal after load', () => {
    const fixture = TestBed.createComponent(ProjectItem);
    fixture.detectChanges();
    flush();
    expect(fixture.componentInstance.members().length).toBe(1);
  });

  it('should set tasks signal after load', () => {
    const fixture = TestBed.createComponent(ProjectItem);
    fixture.detectChanges();
    flush();
    expect(fixture.componentInstance.tasks().length).toBe(1);
  });

  it('should set currentUserRole for ADMIN', () => {
    localStorage.setItem('currentUser', JSON.stringify({ id: 1 }));
    const fixture = TestBed.createComponent(ProjectItem);
    fixture.detectChanges();
    flush();
    expect(fixture.componentInstance.currentUserRole()).toBe('ADMIN');
  });

  it('should toggle task form', () => {
    const fixture = TestBed.createComponent(ProjectItem);
    fixture.detectChanges();
    flush();
    const app = fixture.componentInstance;
    expect(app.showTaskForm()).toBeFalsy();
    app.toggleTaskForm();
    expect(app.showTaskForm()).toBeTruthy();
  });

  it('should toggle invite form', () => {
    const fixture = TestBed.createComponent(ProjectItem);
    fixture.detectChanges();
    flush();
    const app = fixture.componentInstance;
    expect(app.showInviteForm()).toBeFalsy();
    app.toggleInviteForm();
    expect(app.showInviteForm()).toBeTruthy();
  });

  it('should navigate back on goBack', () => {
    const fixture = TestBed.createComponent(ProjectItem);
    fixture.detectChanges();
    flush();

    const router = (fixture.componentInstance as any).router;
    const spy = vi.spyOn(router, 'navigate');

    fixture.componentInstance.goBack();
    expect(spy).toHaveBeenCalledWith(['/projects']);
  });
});