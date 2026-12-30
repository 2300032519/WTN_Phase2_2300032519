import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { appConfig } from './app.config';
import { Courses, Register } from './pages';

describe('form validation', () => {
  beforeEach(() => {
    sessionStorage.setItem('session', JSON.stringify({ token: 'a.e30.c', role: 'ADMIN' }));
    TestBed.configureTestingModule({ providers: [...appConfig.providers, provideHttpClientTesting()] });
  });

  it('enables Register only for valid input', async () => {
    const f = TestBed.createComponent(Register);
    const el = f.nativeElement as HTMLElement;
    const fill = async (values: string[]) => {
      el.querySelectorAll('input').forEach((input, i) => {
        input.value = values[i];
        input.dispatchEvent(new Event('input'));
      });
      await f.whenStable();
    };
    await f.whenStable();
    const button = el.querySelector('button')!;
    await fill(['', '', '', '', '']);
    expect(button.disabled).toBe(true);
    await fill(['Meena', 'CSE', 'bad', 'meena', 'secret1']);
    expect(button.disabled).toBe(true);
    await fill(['Meena', 'CSE', 'm@x.com', 'meena', '123']);
    expect(button.disabled).toBe(true);
    await fill(['Meena', 'CSE', 'm@x.com', 'meena', 'secret1']);
    expect(button.disabled).toBe(false);
  });

  it('does not post an empty course', async () => {
    const f = TestBed.createComponent(Courses);
    const http = TestBed.inject(HttpTestingController);
    await f.whenStable();
    http.expectOne('/api/courses').flush([]);
    f.nativeElement.querySelector('button[type=submit]').click();
    await f.whenStable();
    http.expectNone('/api/courses');
    expect(f.nativeElement.textContent).toContain('Fill in every field');
  });
});
