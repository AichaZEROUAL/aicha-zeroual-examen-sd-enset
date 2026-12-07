import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { App } from './app';

describe('App', () => {
  it('affiche les trois entrées du menu', async () => {
    await TestBed.configureTestingModule({ imports: [App], providers: [provideRouter([])] }).compileComponents();

    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();

    const links = fixture.nativeElement.querySelectorAll('.nav-link');
    expect([...links].map((a) => a.textContent.trim())).toEqual(['Bénéficiaires', 'Virements', 'Assistant']);
  });
});
