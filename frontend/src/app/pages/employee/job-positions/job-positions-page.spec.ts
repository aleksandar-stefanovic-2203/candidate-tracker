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
});
