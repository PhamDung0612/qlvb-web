import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IDonVi } from '../don-vi.model';
import { DonViService } from '../service/don-vi.service';

import { DonViFormService } from './don-vi-form.service';
import { DonViUpdate } from './don-vi-update';

describe('DonVi Management Update Component', () => {
  let comp: DonViUpdate;
  let fixture: ComponentFixture<DonViUpdate>;
  let activatedRoute: ActivatedRoute;
  let donViFormService: DonViFormService;
  let donViService: DonViService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideTranslateService(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(DonViUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    donViFormService = TestBed.inject(DonViFormService);
    donViService = TestBed.inject(DonViService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call DonVi query and add missing value', () => {
      const donVi: IDonVi = { id: 26637 };
      const parent: IDonVi = { id: 7409 };
      donVi.parent = parent;

      const donViCollection: IDonVi[] = [{ id: 7409 }];
      vitest.spyOn(donViService, 'query').mockReturnValue(of(new HttpResponse({ body: donViCollection })));
      const additionalDonVis = [parent];
      const expectedCollection: IDonVi[] = [...additionalDonVis, ...donViCollection];
      vitest.spyOn(donViService, 'addDonViToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ donVi });
      comp.ngOnInit();

      expect(donViService.query).toHaveBeenCalled();
      expect(donViService.addDonViToCollectionIfMissing).toHaveBeenCalledWith(
        donViCollection,
        ...additionalDonVis.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.donVisSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const donVi: IDonVi = { id: 26637 };
      const parent: IDonVi = { id: 7409 };
      donVi.parent = parent;

      activatedRoute.data = of({ donVi });
      comp.ngOnInit();

      expect(comp.donVisSharedCollection()).toContainEqual(parent);
      expect(comp.donVi).toEqual(donVi);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IDonVi>();
      const donVi = { id: 7409 };
      vitest.spyOn(donViFormService, 'getDonVi').mockReturnValue(donVi);
      vitest.spyOn(donViService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ donVi });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(donVi);
      saveSubject.complete();

      // THEN
      expect(donViFormService.getDonVi).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(donViService.update).toHaveBeenCalledWith(expect.objectContaining(donVi));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IDonVi>();
      const donVi = { id: 7409 };
      vitest.spyOn(donViFormService, 'getDonVi').mockReturnValue({ id: null });
      vitest.spyOn(donViService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ donVi: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(donVi);
      saveSubject.complete();

      // THEN
      expect(donViFormService.getDonVi).toHaveBeenCalled();
      expect(donViService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IDonVi>();
      const donVi = { id: 7409 };
      vitest.spyOn(donViService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ donVi });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(donViService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareDonVi', () => {
      it('should forward to donViService', () => {
        const entity = { id: 7409 };
        const entity2 = { id: 26637 };
        vitest.spyOn(donViService, 'compareDonVi');
        comp.compareDonVi(entity, entity2);
        expect(donViService.compareDonVi).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
