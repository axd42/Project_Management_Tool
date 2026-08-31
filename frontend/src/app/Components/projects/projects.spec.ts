import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { Projects } from './projects';

describe('Projects', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Projects],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([])
      ]
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should create', () => {
    const fixture = TestBed.createComponent(Projects);
    fixture.detectChanges();
    httpMock.expectOne('http://localhost:8080/api/projects').flush([]);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should display projects after loading', () => {
    const fixture = TestBed.createComponent(Projects);
    fixture.detectChanges();
    const mockProjects = [
      { id: 1, name: 'Projet Alpha', description: 'desc', startingDate: '2025-01-01' },
      { id: 2, name: 'Projet Beta',  description: 'desc', startingDate: '2025-02-01' }
    ];
    httpMock.expectOne('http://localhost:8080/api/projects').flush(mockProjects);
    fixture.detectChanges();
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should submit new project form', () => {
    const fixture = TestBed.createComponent(Projects);
    const app = fixture.componentInstance;
    fixture.detectChanges();
    httpMock.expectOne('http://localhost:8080/api/projects').flush([]);

    app.newProject = { name: 'Nouveau', description: 'test', startingDate: '2025-01-01' };
    app.onSubmit();

    const req = httpMock.expectOne('http://localhost:8080/api/projects');
    expect(req.request.method).toBe('POST');
    req.flush({ id: 3, name: 'Nouveau', description: 'test', startingDate: '2025-01-01' });

    // Reload après création
    httpMock.expectOne('http://localhost:8080/api/projects').flush([]);
    expect(fixture.componentInstance).toBeTruthy();
  });
});