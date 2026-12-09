import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { EmployeeDashboardPage } from './dashboard-page';

describe('EmployeeDashboardPage', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeeDashboardPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('loads the full application list and displays the requested fields', () => {
    const fixture = TestBed.createComponent(EmployeeDashboardPage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/positions').flush([
      { id: 2, title: 'Software Engineer', active: true },
      { id: 4, title: 'QA Engineer', active: false },
    ]);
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
    expect(fixture.nativeElement.textContent).toContain('Software Engineer');
    expect(fixture.nativeElement.querySelectorAll('select')[1].textContent).toContain('QA Engineer');
    expect(fixture.nativeElement.textContent).toContain('LinkedIn');
    expect(fixture.nativeElement.textContent).toContain('Nova prijava');
    expect(fixture.nativeElement.textContent).not.toContain('resume.pdf');
    const tableHeaders = fixture.nativeElement.querySelector('thead')?.textContent;
    expect(tableHeaders).toContain('Kandidat');
    expect(tableHeaders).toContain('Pozicija');
    expect(tableHeaders).toContain('Preporučio');
    expect(tableHeaders).toContain('Datum prijema');
    expect(tableHeaders).toContain('Status');
    expect(fixture.nativeElement.querySelectorAll('thead th').length).toBe(5);
    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(1);
    expect(fixture.nativeElement.querySelectorAll('tbody tr td').length).toBe(5);
    expect(fixture.nativeElement.querySelector('tbody')?.textContent).not.toContain('alex@example.com');
    expect(fixture.nativeElement.querySelector('tbody')?.textContent).not.toContain('Interested in the role');
  });

  it('translates every application status', () => {
    const component = TestBed.createComponent(EmployeeDashboardPage).componentInstance;

    expect(component.statusLabel('NEW')).toBe('Nova prijava');
    expect(component.statusLabel('INVITED')).toBe('Poziv poslat');
    expect(component.statusLabel('ACCEPTED')).toBe('Prijava prihvaćena');
    expect(component.statusLabel('REJECTED')).toBe('Prijava odbijena');
    expect(component.statusLabel('POTENTIAL_CANDIDATE')).toBe('Potencijalni kandidat');
  });

  it('displays 20 applications per page and resets pagination when filtering', () => {
    const fixture = TestBed.createComponent(EmployeeDashboardPage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/positions').flush([]);
    httpTesting.expectOne('/api/applications').flush(
      Array.from({ length: 21 }, (_, index) => {
        const number = index + 1;
        return {
          id: number,
          name: `Candidate ${number}`,
          email: `candidate${number}@example.com`,
          phoneNumber: '+381601234567',
          jobPosition: null,
          recommendation: 'Website',
          cvOriginalName: 'resume.pdf',
          cvStoredName: `stored-cv-${number}.pdf`,
          cvSizeBytes: 1200,
          message: null,
          consentGivenAt: '2026-03-14T10:15:30Z',
          receivedAt: new Date(Date.UTC(2026, 0, number)).toISOString(),
          status: 'NEW',
        };
      }),
    );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(20);
    expect(fixture.nativeElement.textContent).toContain('Strana 1 od 2');
    expect(
      Array.from(
        fixture.nativeElement.querySelectorAll('tbody tr td:first-child'),
        (cell: HTMLTableCellElement) => cell.textContent?.trim(),
      ),
    ).not.toContain('Candidate 1');

    const nextButton = fixture.nativeElement.querySelectorAll(
      '.pagination-controls button',
    )[1] as HTMLButtonElement;
    nextButton.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(1);
    expect(fixture.nativeElement.querySelector('tbody')?.textContent).toContain('Candidate 1');
    expect(fixture.nativeElement.textContent).toContain('Strana 2 od 2');

    const searchInput = fixture.nativeElement.querySelector(
      'input[type="search"]',
    ) as HTMLInputElement;
    searchInput.value = 'candidate21@example.com';
    searchInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(1);
    expect(fixture.nativeElement.querySelector('tbody')?.textContent).toContain('Candidate 21');
    expect(fixture.nativeElement.textContent).not.toContain('Strana 2 od 2');
  });

  it('filters applications by status and position, and can clear filters', () => {
    const fixture = TestBed.createComponent(EmployeeDashboardPage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/positions').flush([
      { id: 2, title: 'Software Engineer', active: true },
      { id: 3, title: 'Product Designer', active: true },
      { id: 4, title: 'QA Engineer', active: false },
    ]);
    httpTesting.expectOne('/api/applications').flush([
      {
        id: 1,
        name: 'New Candidate',
        email: 'new@example.com',
        phoneNumber: '+381601111111',
        jobPosition: { id: 2, title: 'Software Engineer', active: true },
        recommendation: 'LinkedIn',
        cvOriginalName: 'new.pdf',
        cvStoredName: 'new-stored.pdf',
        cvSizeBytes: 1200,
        message: null,
        consentGivenAt: '2026-03-14T10:15:30Z',
        receivedAt: '2026-03-15T10:15:30Z',
        status: 'NEW',
      },
      {
        id: 2,
        name: 'Accepted Candidate',
        email: 'accepted@example.com',
        phoneNumber: '+381602222222',
        jobPosition: { id: 3, title: 'Product Designer', active: true },
        recommendation: 'Referral',
        cvOriginalName: 'accepted.pdf',
        cvStoredName: 'accepted-stored.pdf',
        cvSizeBytes: 1400,
        message: null,
        consentGivenAt: '2026-03-14T10:15:30Z',
        receivedAt: '2026-03-14T10:15:30Z',
        status: 'ACCEPTED',
      },
      {
        id: 3,
        name: 'General Candidate',
        email: 'general@example.com',
        phoneNumber: '+381603333333',
        jobPosition: null,
        recommendation: 'Website',
        cvOriginalName: 'general.pdf',
        cvStoredName: 'general-stored.pdf',
        cvSizeBytes: 1000,
        message: null,
        consentGivenAt: '2026-03-14T10:15:30Z',
        receivedAt: '2026-03-16T10:15:30Z',
        status: 'NEW',
      },
    ]);
    fixture.detectChanges();

    expect(
      Array.from(
        fixture.nativeElement.querySelectorAll('tbody tr td:first-child'),
        (cell: HTMLTableCellElement) => cell.textContent?.trim(),
      ),
    ).toEqual(['General Candidate', 'New Candidate', 'Accepted Candidate']);

    const searchInput = fixture.nativeElement.querySelector(
      'input[type="search"]',
    ) as HTMLInputElement;
    searchInput.value = 'general candidate';
    searchInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(1);
    expect(fixture.nativeElement.querySelector('tbody')?.textContent).toContain('General Candidate');

    searchInput.value = 'ACCEPTED@example.com';
    searchInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(1);
    expect(fixture.nativeElement.querySelector('tbody')?.textContent).toContain('Accepted Candidate');

    searchInput.value = 'accepted candidate';
    searchInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    const statusFilter = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    statusFilter.value = 'ACCEPTED';
    statusFilter.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    const positionFilter = fixture.nativeElement.querySelectorAll('select')[1] as HTMLSelectElement;
    positionFilter.value = '3';
    positionFilter.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(1);
    expect(fixture.nativeElement.querySelector('tbody')?.textContent).toContain('Accepted Candidate');

    positionFilter.value = '2';
    positionFilter.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Nema prijava koje odgovaraju izabranim filterima.');
    expect(fixture.nativeElement.querySelector('tbody')).toBeNull();

    positionFilter.value = '4';
    positionFilter.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Nema prijava koje odgovaraju izabranim filterima.');

    const clearButton = fixture.nativeElement.querySelector('.clear-filters') as HTMLButtonElement;
    clearButton.click();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(3);
  });

  it('filters general applications separately from position-based applications', () => {
    const fixture = TestBed.createComponent(EmployeeDashboardPage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/positions').flush([
      { id: 3, title: 'Product Designer', active: true },
      { id: 4, title: 'Account Manager', active: true },
    ]);
    httpTesting.expectOne('/api/applications').flush([
      {
        id: 1,
        name: 'General Candidate',
        email: 'general@example.com',
        phoneNumber: '+381603333333',
        jobPosition: null,
        recommendation: 'Website',
        cvOriginalName: 'general.pdf',
        cvStoredName: 'general-stored.pdf',
        cvSizeBytes: 1000,
        message: null,
        consentGivenAt: '2026-03-14T10:15:30Z',
        receivedAt: '2026-03-14T10:15:30Z',
        status: 'NEW',
      },
      {
        id: 2,
        name: 'Position Candidate',
        email: 'position@example.com',
        phoneNumber: '+381604444444',
        jobPosition: { id: 3, title: 'Product Designer', active: true },
        recommendation: 'Referral',
        cvOriginalName: 'position.pdf',
        cvStoredName: 'position-stored.pdf',
        cvSizeBytes: 1400,
        message: null,
        consentGivenAt: '2026-03-14T10:15:30Z',
        receivedAt: '2026-03-14T10:15:30Z',
        status: 'ACCEPTED',
      },
    ]);
    fixture.detectChanges();

    const positionFilter = fixture.nativeElement.querySelectorAll('select')[1] as HTMLSelectElement;
    expect(Array.from(positionFilter.options, (option) => option.textContent)).toEqual([
      'Sve pozicije',
      'Generalna prijava',
      'Account Manager',
      'Product Designer',
    ]);
    positionFilter.value = 'general';
    positionFilter.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(1);
    expect(fixture.nativeElement.querySelector('tbody')?.textContent).toContain('General Candidate');
  });
});
