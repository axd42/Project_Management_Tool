import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { ActivatedRoute } from '@angular/router';
import { TaskItem } from './task-item';

const mockTask = {
  id: 1, name: 'Test task', description: 'desc',
  status: 'TODO', priority: 'MEDIUM', projectId: 1,
  assignedUsers: [{ userId: 2, username: 'bob' }]
};

const mockMembers = [
  { userId: 1, username: 'alice', role: 'ADMIN' },
  { userId: 2, username: 'bob',   role: 'MEMBER' }
];

describe('TaskItem', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TaskItem],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: { get: () => null } } }
        }
      ]
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  const setup = (fixture: any, role = 'ADMIN') => {
    fixture.componentInstance.task     = mockTask as any;
    fixture.componentInstance.members  = mockMembers;
    fixture.componentInstance.userRole = role;
    fixture.detectChanges();
  };

  it('should create', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should render task name', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    expect(fixture.nativeElement.textContent).toContain('Test task');
  });

  it('should render task description', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    expect(fixture.nativeElement.textContent).toContain('desc');
  });

  it('should render assigned user', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    expect(fixture.nativeElement.textContent).toContain('bob');
  });

  it('should show edit button for ADMIN', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture, 'ADMIN');
    expect(fixture.nativeElement.querySelector('button')).toBeTruthy();
  });

  it('should not show edit button for OBSERVER', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture, 'OBSERVER');
    fixture.detectChanges();
    const editBtn = Array.from(fixture.nativeElement.querySelectorAll('button'))
      .find((b: any) => b.textContent.includes('✏️'));
    expect(editBtn).toBeFalsy();
  });

  it('should render edit form when toggled', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    fixture.componentInstance.toggleEdit();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Sauvegarder');
  });

  it('should render member checkboxes in edit form', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    fixture.componentInstance.toggleEdit();
    fixture.detectChanges();
    const checkboxes = fixture.nativeElement.querySelectorAll('input[type="checkbox"]');
    expect(checkboxes.length).toBe(mockMembers.length);
  });

  it('should prefill edit form with task values', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    fixture.componentInstance.toggleEdit();
    expect(fixture.componentInstance.editTask().name).toBe('Test task');
    expect(fixture.componentInstance.editTask().priority).toBe('MEDIUM');
  });

  it('should detect assigned user correctly', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    fixture.componentInstance.toggleEdit();
    expect(fixture.componentInstance.isAssigned(2)).toBeTruthy();
    expect(fixture.componentInstance.isAssigned(99)).toBeFalsy();
  });

  it('should toggle assignment on check', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    fixture.componentInstance.toggleEdit();
    fixture.componentInstance.toggleAssignment(5, { target: { checked: true } } as any);
    expect(fixture.componentInstance.isAssigned(5)).toBeTruthy();
  });

  it('should remove assignment on uncheck', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    fixture.componentInstance.toggleEdit();
    fixture.componentInstance.toggleAssignment(2, { target: { checked: false } } as any);
    expect(fixture.componentInstance.isAssigned(2)).toBeFalsy();
  });

  it('isDetailPage should be false in kanban mode', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    expect(fixture.componentInstance.isDetailPage()).toBeFalsy();
  });

  it('should render status button', () => {
    const fixture = TestBed.createComponent(TaskItem);
    setup(fixture);
    const buttons = fixture.nativeElement.querySelectorAll('button');
    const statusBtn = Array.from(buttons).find((b: any) => b.textContent.includes('Démarrer'));
    expect(statusBtn).toBeTruthy();
  });

  it('should show Terminer for IN_PROGRESS task', () => {
    const fixture = TestBed.createComponent(TaskItem);
    fixture.componentInstance.task = { ...mockTask, status: 'IN_PROGRESS' } as any;
    fixture.componentInstance.members  = mockMembers;
    fixture.componentInstance.userRole = 'ADMIN';
    fixture.detectChanges();
    const buttons = fixture.nativeElement.querySelectorAll('button');
    const statusBtn = Array.from(buttons).find((b: any) => b.textContent.includes('Terminer'));
    expect(statusBtn).toBeTruthy();
  });
});