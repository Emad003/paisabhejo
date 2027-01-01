import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Payees } from './payees';

describe('Payees', () => {
  let component: Payees;
  let fixture: ComponentFixture<Payees>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Payees],
    }).compileComponents();

    fixture = TestBed.createComponent(Payees);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
