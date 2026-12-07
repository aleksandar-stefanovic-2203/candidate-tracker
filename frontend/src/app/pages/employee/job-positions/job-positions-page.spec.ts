import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { JobPositionsPage } from './job-positions-page';

describe('JobPositionsPage', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [JobPositionsPage],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('lists positions and updates the active status when its status is clicked', () => {
    const fixture = TestBed.createComponent(JobPositionsPage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/positions').flush([
      { id: 8, title: 'Software Engineer', active: true },
      { id: 3, title: 'Product Designer', active: false },
    ]);
    fixture.detectChanges();

    const rows = fixture.nativeElement.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('Product Designer');
    expect(rows[1].textContent).toContain('Software Engineer');

    const toggleButton = rows[0].querySelector('button') as HTMLButtonElement;
    expect(toggleButton.textContent.trim()).toBe('Neaktivna');
    toggleButton.click();

    const request = httpTesting.expectOne('/api/positions/3/active');
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toEqual({ active: true });
    request.flush({ id: 3, title: 'Product Designer', active: true });
    fixture.detectChanges();

    expect(toggleButton.textContent.trim()).toBe('Aktivna');
  });

  it('creates and renames positions', () => {
    const fixture = TestBed.createComponent(JobPositionsPage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/positions').flush([
      { id: 3, title: 'Product Designer', active: false },
    ]);
    fixture.detectChanges();

    const titleInput = fixture.nativeElement.querySelector('#new-position-title') as HTMLInputElement;
    titleInput.value = 'Backend Engineer';
    titleInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    const form = fixture.nativeElement.querySelector('.position-form') as HTMLFormElement;
    form.dispatchEvent(new Event('submit'));

    const createRequest = httpTesting.expectOne('/api/positions');
    expect(createRequest.request.method).toBe('POST');
    expect(createRequest.request.body).toEqual({ title: 'Backend Engineer' });
    createRequest.flush({ id: 4, title: 'Backend Engineer', active: true });
    fixture.detectChanges();

    const rows = fixture.nativeElement.querySelectorAll('tbody tr');
    const createRow = Array.from(rows as NodeListOf<HTMLElement>).find((row) =>
      (row as HTMLElement).textContent?.includes('Backend Engineer'),
    ) as HTMLElement;
    const renameButton = createRow.querySelector('.action-button') as HTMLButtonElement;
    renameButton.click();
    fixture.detectChanges();

    const renameInput = createRow.querySelector('.rename-input') as HTMLInputElement;
    renameInput.value = 'Senior Backend Engineer';
    renameInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    const saveButton = createRow.querySelector('.save-button') as HTMLButtonElement;
    saveButton.click();

    const renameRequest = httpTesting.expectOne('/api/positions/4/title');
    expect(renameRequest.request.method).toBe('PATCH');
    expect(renameRequest.request.body).toEqual({ title: 'Senior Backend Engineer' });
    renameRequest.flush({ id: 4, title: 'Senior Backend Engineer', active: true });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Senior Backend Engineer');
  });
});
