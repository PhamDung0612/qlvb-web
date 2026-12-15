import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { DonViService } from 'app/entities/don-vi/service/don-vi.service';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { SoVanBanService } from 'app/entities/so-van-ban/service/so-van-ban.service';
import { ISoVanBan } from 'app/entities/so-van-ban/so-van-ban.model';
import { VanBanService } from '../service/van-ban.service';
import { IVanBan } from '../van-ban.model';

import { VanBanFormService } from './van-ban-form.service';
import { VanBanUpdate } from './van-ban-update';

describe('VanBan Management Update Component', () => {
  let comp: VanBanUpdate;
  let fixture: ComponentFixture<VanBanUpdate>;
  let activatedRoute: ActivatedRoute;
  let vanBanFormService: VanBanFormService;
  let vanBanService: VanBanService;
  let donViService: DonViService;
  let soVanBanService: SoVanBanService;
  let nguoiDungService: NguoiDungService;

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

    fixture = TestBed.createComponent(VanBanUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    vanBanFormService = TestBed.inject(VanBanFormService);
    vanBanService = TestBed.inject(VanBanService);
    donViService = TestBed.inject(DonViService);
    soVanBanService = TestBed.inject(SoVanBanService);
    nguoiDungService = TestBed.inject(NguoiDungService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call DonVi query and add missing value', () => {
      const vanBan: IVanBan = { id: 29923 };
      const donVi: IDonVi = { id: 7409 };
      vanBan.donVi = donVi;

      const donViCollection: IDonVi[] = [{ id: 7409 }];
      vitest.spyOn(donViService, 'query').mockReturnValue(of(new HttpResponse({ body: donViCollection })));
      const additionalDonVis = [donVi];
      const expectedCollection: IDonVi[] = [...additionalDonVis, ...donViCollection];
      vitest.spyOn(donViService, 'addDonViToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ vanBan });
      comp.ngOnInit();

      expect(donViService.query).toHaveBeenCalled();
      expect(donViService.addDonViToCollectionIfMissing).toHaveBeenCalledWith(
        donViCollection,
        ...additionalDonVis.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.donVisSharedCollection()).toEqual(expectedCollection);
    });

    it('should call SoVanBan query and add missing value', () => {
      const vanBan: IVanBan = { id: 29923 };
      const soVanBan: ISoVanBan = { id: 14145 };
      vanBan.soVanBan = soVanBan;

      const soVanBanCollection: ISoVanBan[] = [{ id: 14145 }];
      vitest.spyOn(soVanBanService, 'query').mockReturnValue(of(new HttpResponse({ body: soVanBanCollection })));
      const additionalSoVanBans = [soVanBan];
      const expectedCollection: ISoVanBan[] = [...additionalSoVanBans, ...soVanBanCollection];
      vitest.spyOn(soVanBanService, 'addSoVanBanToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ vanBan });
      comp.ngOnInit();

      expect(soVanBanService.query).toHaveBeenCalled();
      expect(soVanBanService.addSoVanBanToCollectionIfMissing).toHaveBeenCalledWith(
        soVanBanCollection,
        ...additionalSoVanBans.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.soVanBansSharedCollection()).toEqual(expectedCollection);
    });

    it('should call NguoiDung query and add missing value', () => {
      const vanBan: IVanBan = { id: 29923 };
      const nguoiTao: INguoiDung = { id: 27009 };
      vanBan.nguoiTao = nguoiTao;
      const nguoiXuLy: INguoiDung = { id: 27009 };
      vanBan.nguoiXuLy = nguoiXuLy;

      const nguoiDungCollection: INguoiDung[] = [{ id: 27009 }];
      vitest.spyOn(nguoiDungService, 'query').mockReturnValue(of(new HttpResponse({ body: nguoiDungCollection })));
      const additionalNguoiDungs = [nguoiTao, nguoiXuLy];
      const expectedCollection: INguoiDung[] = [...additionalNguoiDungs, ...nguoiDungCollection];
      vitest.spyOn(nguoiDungService, 'addNguoiDungToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ vanBan });
      comp.ngOnInit();

      expect(nguoiDungService.query).toHaveBeenCalled();
      expect(nguoiDungService.addNguoiDungToCollectionIfMissing).toHaveBeenCalledWith(
        nguoiDungCollection,
        ...additionalNguoiDungs.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.nguoiDungsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const vanBan: IVanBan = { id: 29923 };
      const donVi: IDonVi = { id: 7409 };
      vanBan.donVi = donVi;
      const soVanBan: ISoVanBan = { id: 14145 };
      vanBan.soVanBan = soVanBan;
      const nguoiTao: INguoiDung = { id: 27009 };
      vanBan.nguoiTao = nguoiTao;
      const nguoiXuLy: INguoiDung = { id: 27009 };
      vanBan.nguoiXuLy = nguoiXuLy;

      activatedRoute.data = of({ vanBan });
      comp.ngOnInit();

      expect(comp.donVisSharedCollection()).toContainEqual(donVi);
      expect(comp.soVanBansSharedCollection()).toContainEqual(soVanBan);
      expect(comp.nguoiDungsSharedCollection()).toContainEqual(nguoiTao);
      expect(comp.nguoiDungsSharedCollection()).toContainEqual(nguoiXuLy);
      expect(comp.vanBan).toEqual(vanBan);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IVanBan>();
      const vanBan = { id: 14904 };
      vitest.spyOn(vanBanFormService, 'getVanBan').mockReturnValue(vanBan);
      vitest.spyOn(vanBanService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ vanBan });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(vanBan);
      saveSubject.complete();

      // THEN
      expect(vanBanFormService.getVanBan).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(vanBanService.update).toHaveBeenCalledWith(expect.objectContaining(vanBan));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IVanBan>();
      const vanBan = { id: 14904 };
      vitest.spyOn(vanBanFormService, 'getVanBan').mockReturnValue({ id: null });
      vitest.spyOn(vanBanService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ vanBan: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(vanBan);
      saveSubject.complete();

      // THEN
      expect(vanBanFormService.getVanBan).toHaveBeenCalled();
      expect(vanBanService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IVanBan>();
      const vanBan = { id: 14904 };
      vitest.spyOn(vanBanService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ vanBan });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(vanBanService.update).toHaveBeenCalled();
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

    describe('compareSoVanBan', () => {
      it('should forward to soVanBanService', () => {
        const entity = { id: 14145 };
        const entity2 = { id: 18000 };
        vitest.spyOn(soVanBanService, 'compareSoVanBan');
        comp.compareSoVanBan(entity, entity2);
        expect(soVanBanService.compareSoVanBan).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareNguoiDung', () => {
      it('should forward to nguoiDungService', () => {
        const entity = { id: 27009 };
        const entity2 = { id: 29205 };
        vitest.spyOn(nguoiDungService, 'compareNguoiDung');
        comp.compareNguoiDung(entity, entity2);
        expect(nguoiDungService.compareNguoiDung).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
