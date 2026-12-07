import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { ApplicationDetailsPage } from './application-details-page';

describe('ApplicationDetailsPage', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ApplicationDetailsPage],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '42' }) } },
        },
      ],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('loads and displays the application identified by the route parameter', () => {
    const fixture = TestBed.createComponent(ApplicationDetailsPage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/applications/42').flush({
      id: 42,
      name: 'Alex Candidate',
      email: 'alex@example.com',
      phoneNumber: '+381602222222',
      jobPosition: { id: 3, title: 'Product Designer', active: true },
      recommendation: 'Referral',
      cvOriginalName: 'resume.pdf',
      cvStoredName: 'stored-cv.pdf',
      cvSizeBytes: 2400,
      message: 'Interested in the role',
      consentGivenAt: '2026-03-14T10:15:30Z',
      receivedAt: '2026-03-15T10:15:30Z',
      status: 'ACCEPTED',
    });
    httpTesting.expectOne('/api/applications/42/notes').flush([
      {
        id: 5,
        message: 'Zakazan razgovor sledeće nedelje.',
        createdAt: '2026-03-16T10:15:30Z',
        employeeId: 12,
        employeeName: 'Employee',
      },
      {
        id: 4,
        message: 'Ranija beleška.',
        createdAt: '2026-03-15T10:15:30Z',
        employeeId: 12,
        employeeName: 'Employee',
      },
    ]);
    httpTesting.expectOne('/api/applications/42/status-history').flush([
      {
        id: 8,
        oldStatus: 'NEW',
        newStatus: 'ACCEPTED',
        changedAt: '2026-03-16T11:15:30Z',
        employeeId: 12,
        employeeName: 'Employee',
      },
    ]);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Alex Candidate');
    expect(fixture.nativeElement.textContent).toContain('alex@example.com');
    expect(fixture.nativeElement.textContent).toContain('+381602222222');
    expect(fixture.nativeElement.textContent).toContain('Product Designer');
    expect(fixture.nativeElement.textContent).toContain('Prijava prihvaćena');
    expect(fixture.nativeElement.textContent).toContain('resume.pdf');
    expect(fixture.nativeElement.textContent).toContain('Interested in the role');
    expect(fixture.nativeElement.textContent).toContain('Zakazan razgovor sledeće nedelje.');
    expect(fixture.nativeElement.textContent).toContain('Employee');
    expect(
      (fixture.nativeElement.querySelector('.status-selector select') as HTMLSelectElement).value,
    ).toBe('ACCEPTED');
    expect(fixture.nativeElement.textContent).toContain('Nova prijava');
    expect(fixture.nativeElement.textContent).toContain('Prijava prihvaćena');
    expect(fixture.nativeElement.textContent).toContain('Istorija statusa');
    expect(
      Array.from(
        fixture.nativeElement.querySelectorAll('.note-message'),
        (element: HTMLElement) => element.textContent?.trim(),
      ),
    ).toEqual(['Zakazan razgovor sledeće nedelje.', 'Ranija beleška.']);
    expect(fixture.nativeElement.querySelector('iframe')).not.toBeNull();
    expect(
      fixture.nativeElement.querySelector('.download-button')?.getAttribute('href'),
    ).toBe('/api/applications/42/cv?download=true');
  });

  it('shows a not-found message when the application ID does not exist', () => {
    const fixture = TestBed.createComponent(ApplicationDetailsPage);
    fixture.detectChanges();

    httpTesting
      .expectOne('/api/applications/42')
      .flush(null, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Prijava nije pronađena.');
  });

  it('creates a note for the displayed application', () => {
    const fixture = TestBed.createComponent(ApplicationDetailsPage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/applications/42').flush({
      id: 42,
      name: 'Alex Candidate',
      email: 'alex@example.com',
      phoneNumber: '+381602222222',
      jobPosition: null,
      recommendation: 'Referral',
      cvOriginalName: 'resume.pdf',
      cvStoredName: 'stored-cv.pdf',
      cvSizeBytes: 2400,
      message: null,
      consentGivenAt: '2026-03-14T10:15:30Z',
      receivedAt: '2026-03-15T10:15:30Z',
      status: 'NEW',
    });
    httpTesting.expectOne('/api/applications/42/notes').flush([]);
    httpTesting.expectOne('/api/applications/42/status-history').flush([]);
    fixture.detectChanges();

    const textarea = fixture.nativeElement.querySelector('#note-message') as HTMLTextAreaElement;
    textarea.value = 'Pozvati kandidata sutra.';
    textarea.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    const form = fixture.nativeElement.querySelector('.note-form') as HTMLFormElement;
    form.dispatchEvent(new Event('submit'));

    const request = httpTesting.expectOne('/api/applications/42/notes');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ message: 'Pozvati kandidata sutra.' });
    request.flush({
      id: 6,
      message: 'Pozvati kandidata sutra.',
      createdAt: '2026-03-16T11:15:30Z',
      employeeId: 12,
      employeeName: 'Employee',
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Pozvati kandidata sutra.');
  });

  it('updates the application status and reloads status history', () => {
    const fixture = TestBed.createComponent(ApplicationDetailsPage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/applications/42').flush({
      id: 42,
      name: 'Alex Candidate',
      email: 'alex@example.com',
      phoneNumber: '+381602222222',
      jobPosition: null,
      recommendation: 'Referral',
      cvOriginalName: 'resume.pdf',
      cvStoredName: 'stored-cv.pdf',
      cvSizeBytes: 2400,
      message: null,
      consentGivenAt: '2026-03-14T10:15:30Z',
      receivedAt: '2026-03-15T10:15:30Z',
      status: 'NEW',
    });
    httpTesting.expectOne('/api/applications/42/notes').flush([]);
    httpTesting.expectOne('/api/applications/42/status-history').flush([]);
    fixture.detectChanges();

    const statusSelect = fixture.nativeElement.querySelector(
      '.status-selector select',
    ) as HTMLSelectElement;
    statusSelect.value = 'INVITED';
    statusSelect.dispatchEvent(new Event('change'));

    const updateRequest = httpTesting.expectOne('/api/applications/42/status');
    expect(updateRequest.request.method).toBe('PATCH');
    expect(updateRequest.request.body).toEqual({ status: 'INVITED' });
    updateRequest.flush({
      id: 42,
      name: 'Alex Candidate',
      email: 'alex@example.com',
      phoneNumber: '+381602222222',
      jobPosition: null,
      recommendation: 'Referral',
      cvOriginalName: 'resume.pdf',
      cvStoredName: 'stored-cv.pdf',
      cvSizeBytes: 2400,
      message: null,
      consentGivenAt: '2026-03-14T10:15:30Z',
      receivedAt: '2026-03-15T10:15:30Z',
      status: 'INVITED',
    });
    httpTesting.expectOne('/api/applications/42/status-history').flush([
      {
        id: 9,
        oldStatus: 'NEW',
        newStatus: 'INVITED',
        changedAt: '2026-03-16T12:15:30Z',
        employeeId: 12,
        employeeName: 'Employee',
      },
    ]);
    fixture.detectChanges();

    expect(statusSelect.value).toBe('INVITED');
    expect(fixture.nativeElement.textContent).toContain('Nova prijava');
    expect(fixture.nativeElement.textContent).toContain('Poziv poslat');
  });
});
