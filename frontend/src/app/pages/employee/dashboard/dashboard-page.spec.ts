import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { EmployeeDashboardPage } from './dashboard-page';

describe('EmployeeDashboardPage', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeeDashboardPage],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('loads the full application list and displays the requested fields', () => {
    const fixture = TestBed.createComponent(EmployeeDashboardPage);
    fixture.detectChanges();

    const request = httpTesting.expectOne('/api/applications');
    expect(request.request.method).toBe('GET');
    request.flush([
      {
        id: 7,
        name: 'Alex Candidate',
        email: 'alex@example.com',
        phoneNumber: '+381601234567',
        jobPosition: { id: 2, title: 'Software Engineer', active: true },
        recommendation: 'LinkedIn',
        cvOriginalName: 'resume.pdf',
        cvStoredName: 'stored-cv.pdf',
        cvSizeBytes: 1200,
        message: 'Interested in the role',
        consentGivenAt: '2026-03-14T10:15:30Z',
        receivedAt: '2026-03-14T10:15:30Z',
        status: 'NEW',
      },
    ]);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Alex Candidate');
    expect(fixture.nativeElement.textContent).toContain('alex@example.com');
    expect(fixture.nativeElement.textContent).toContain('+381601234567');
    expect(fixture.nativeElement.textContent).toContain('Software Engineer');
    expect(fixture.nativeElement.textContent).toContain('LinkedIn');
    expect(fixture.nativeElement.textContent).toContain('Interested in the role');
    expect(fixture.nativeElement.textContent).toContain('NEW');
    expect(fixture.nativeElement.textContent).not.toContain('resume.pdf');
  });
});
