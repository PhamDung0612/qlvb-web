import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { DonViService } from 'app/entities/don-vi/service/don-vi.service';
import { SoVanBanService } from '../service/so-van-ban.service';
import { ISoVanBan } from '../so-van-ban.model';

import { SoVanBanFormService } from './so-van-ban-form.service';
import { SoVanBanUpdate } from './so-van-ban-update';

describe('SoVanBan Management Update Component', () => {
  let comp: SoVanBanUpdate;
  let fixture: ComponentFixture<SoVanBanUpdate>;
  let activatedRoute: ActivatedRoute;
  let soVanBanFormService: SoVanBanFormService;
  let soVanBanService: SoVanBanService;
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

    fixture = TestBed.createComponent(SoVanBanUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    soVanBanFormService = TestBed.inject(SoVanBanFormService);
    soVanBanService = TestBed.inject(SoVanBanService);
    donViService = TestBed.inject(DonViService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call DonVi query and add missing value', () => {
      const soVanBan: ISoVanBan = { id: 18000 };
      const donVi: IDonVi = { id: 7409 };
      soVanBan.donVi = donVi;

      const donViCollection: IDonVi[] = [{ id: 7409 }];
      vitest.spyOn(donViService, 'query').mockReturnValue(of(new HttpResponse({ body: donViCollection })));
      const additionalDonVis = [donVi];
      const expectedCollection: IDonVi[] = [...additionalDonVis, ...donViCollection];
      vitest.spyOn(donViService, 'addDonViToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ soVanBan });
      comp.ngOnInit();

      expect(donViService.query).toHaveBeenCalled();
      expect(donViService.addDonViToCollectionIfMissing).toHaveBeenCalledWith(
        donViCollection,
        ...additionalDonVis.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.donVisSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const soVanBan: ISoVanBan = { id: 18000 };
      const donVi: IDonVi = { id: 7409 };
      soVanBan.donVi = donVi;

      activatedRoute.data = of({ soVanBan });
      comp.ngOnInit();

      expect(comp.donVisSharedCollection()).toContainEqual(donVi);
      expect(comp.soVanBan).toEqual(soVanBan);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ISoVanBan>();
      const soVanBan = { id: 14145 };
      vitest.spyOn(soVanBanFormService, 'getSoVanBan').mockReturnValue(soVanBan);
      vitest.spyOn(soVanBanService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ soVanBan });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(soVanBan);
      saveSubject.complete();

      // THEN
      expect(soVanBanFormService.getSoVanBan).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(soVanBanService.update).toHaveBeenCalledWith(expect.objectContaining(soVanBan));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ISoVanBan>();
      const soVanBan = { id: 14145 };
      vitest.spyOn(soVanBanFormService, 'getSoVanBan').mockReturnValue({ id: null });
      vitest.spyOn(soVanBanService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ soVanBan: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(soVanBan);
      saveSubject.complete();

      // THEN
      expect(soVanBanFormService.getSoVanBan).toHaveBeenCalled();
      expect(soVanBanService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ISoVanBan>();
      const soVanBan = { id: 14145 };
      vitest.spyOn(soVanBanService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ soVanBan });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(soVanBanService.update).toHaveBeenCalled();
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
