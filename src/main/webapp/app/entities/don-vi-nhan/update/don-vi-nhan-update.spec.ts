import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { DonViService } from 'app/entities/don-vi/service/don-vi.service';
import { VanBanService } from 'app/entities/van-ban/service/van-ban.service';
import { IVanBan } from 'app/entities/van-ban/van-ban.model';
import { IDonViNhan } from '../don-vi-nhan.model';
import { DonViNhanService } from '../service/don-vi-nhan.service';

import { DonViNhanFormService } from './don-vi-nhan-form.service';
import { DonViNhanUpdate } from './don-vi-nhan-update';

describe('DonViNhan Management Update Component', () => {
  let comp: DonViNhanUpdate;
  let fixture: ComponentFixture<DonViNhanUpdate>;
  let activatedRoute: ActivatedRoute;
  let donViNhanFormService: DonViNhanFormService;
  let donViNhanService: DonViNhanService;
  let vanBanService: VanBanService;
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

    fixture = TestBed.createComponent(DonViNhanUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    donViNhanFormService = TestBed.inject(DonViNhanFormService);
    donViNhanService = TestBed.inject(DonViNhanService);
    vanBanService = TestBed.inject(VanBanService);
    donViService = TestBed.inject(DonViService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call VanBan query and add missing value', () => {
      const donViNhan: IDonViNhan = { id: 24925 };
      const vanBanDi: IVanBan = { id: 14904 };
      donViNhan.vanBanDi = vanBanDi;
      const vanBanDen: IVanBan = { id: 14904 };
      donViNhan.vanBanDen = vanBanDen;

      const vanBanCollection: IVanBan[] = [{ id: 14904 }];
      vitest.spyOn(vanBanService, 'query').mockReturnValue(of(new HttpResponse({ body: vanBanCollection })));
      const additionalVanBans = [vanBanDi, vanBanDen];
      const expectedCollection: IVanBan[] = [...additionalVanBans, ...vanBanCollection];
      vitest.spyOn(vanBanService, 'addVanBanToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ donViNhan });
      comp.ngOnInit();

      expect(vanBanService.query).toHaveBeenCalled();
      expect(vanBanService.addVanBanToCollectionIfMissing).toHaveBeenCalledWith(
        vanBanCollection,
        ...additionalVanBans.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.vanBansSharedCollection()).toEqual(expectedCollection);
    });

    it('should call DonVi query and add missing value', () => {
      const donViNhan: IDonViNhan = { id: 24925 };
      const donVi: IDonVi = { id: 7409 };
      donViNhan.donVi = donVi;

      const donViCollection: IDonVi[] = [{ id: 7409 }];
      vitest.spyOn(donViService, 'query').mockReturnValue(of(new HttpResponse({ body: donViCollection })));
      const additionalDonVis = [donVi];
      const expectedCollection: IDonVi[] = [...additionalDonVis, ...donViCollection];
      vitest.spyOn(donViService, 'addDonViToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ donViNhan });
      comp.ngOnInit();

      expect(donViService.query).toHaveBeenCalled();
      expect(donViService.addDonViToCollectionIfMissing).toHaveBeenCalledWith(
        donViCollection,
        ...additionalDonVis.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.donVisSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const donViNhan: IDonViNhan = { id: 24925 };
      const vanBanDi: IVanBan = { id: 14904 };
      donViNhan.vanBanDi = vanBanDi;
      const vanBanDen: IVanBan = { id: 14904 };
      donViNhan.vanBanDen = vanBanDen;
      const donVi: IDonVi = { id: 7409 };
      donViNhan.donVi = donVi;

      activatedRoute.data = of({ donViNhan });
      comp.ngOnInit();

      expect(comp.vanBansSharedCollection()).toContainEqual(vanBanDi);
      expect(comp.vanBansSharedCollection()).toContainEqual(vanBanDen);
      expect(comp.donVisSharedCollection()).toContainEqual(donVi);
      expect(comp.donViNhan).toEqual(donViNhan);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IDonViNhan>();
      const donViNhan = { id: 4612 };
      vitest.spyOn(donViNhanFormService, 'getDonViNhan').mockReturnValue(donViNhan);
      vitest.spyOn(donViNhanService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ donViNhan });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(donViNhan);
      saveSubject.complete();

      // THEN
      expect(donViNhanFormService.getDonViNhan).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(donViNhanService.update).toHaveBeenCalledWith(expect.objectContaining(donViNhan));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IDonViNhan>();
      const donViNhan = { id: 4612 };
      vitest.spyOn(donViNhanFormService, 'getDonViNhan').mockReturnValue({ id: null });
      vitest.spyOn(donViNhanService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ donViNhan: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(donViNhan);
      saveSubject.complete();

      // THEN
      expect(donViNhanFormService.getDonViNhan).toHaveBeenCalled();
      expect(donViNhanService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IDonViNhan>();
      const donViNhan = { id: 4612 };
      vitest.spyOn(donViNhanService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ donViNhan });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(donViNhanService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareVanBan', () => {
      it('should forward to vanBanService', () => {
        const entity = { id: 14904 };
        const entity2 = { id: 29923 };
        vitest.spyOn(vanBanService, 'compareVanBan');
        comp.compareVanBan(entity, entity2);
        expect(vanBanService.compareVanBan).toHaveBeenCalledWith(entity, entity2);
      });
    });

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
