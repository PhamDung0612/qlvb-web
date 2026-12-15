import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { VanBanService } from 'app/entities/van-ban/service/van-ban.service';
import { IVanBan } from 'app/entities/van-ban/van-ban.model';
import { ILuanChuyen } from '../luan-chuyen.model';
import { LuanChuyenService } from '../service/luan-chuyen.service';

import { LuanChuyenFormService } from './luan-chuyen-form.service';
import { LuanChuyenUpdate } from './luan-chuyen-update';

describe('LuanChuyen Management Update Component', () => {
  let comp: LuanChuyenUpdate;
  let fixture: ComponentFixture<LuanChuyenUpdate>;
  let activatedRoute: ActivatedRoute;
  let luanChuyenFormService: LuanChuyenFormService;
  let luanChuyenService: LuanChuyenService;
  let vanBanService: VanBanService;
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

    fixture = TestBed.createComponent(LuanChuyenUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    luanChuyenFormService = TestBed.inject(LuanChuyenFormService);
    luanChuyenService = TestBed.inject(LuanChuyenService);
    vanBanService = TestBed.inject(VanBanService);
    nguoiDungService = TestBed.inject(NguoiDungService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call VanBan query and add missing value', () => {
      const luanChuyen: ILuanChuyen = { id: 27337 };
      const vanBan: IVanBan = { id: 14904 };
      luanChuyen.vanBan = vanBan;

      const vanBanCollection: IVanBan[] = [{ id: 14904 }];
      vitest.spyOn(vanBanService, 'query').mockReturnValue(of(new HttpResponse({ body: vanBanCollection })));
      const additionalVanBans = [vanBan];
      const expectedCollection: IVanBan[] = [...additionalVanBans, ...vanBanCollection];
      vitest.spyOn(vanBanService, 'addVanBanToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ luanChuyen });
      comp.ngOnInit();

      expect(vanBanService.query).toHaveBeenCalled();
      expect(vanBanService.addVanBanToCollectionIfMissing).toHaveBeenCalledWith(
        vanBanCollection,
        ...additionalVanBans.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.vanBansSharedCollection()).toEqual(expectedCollection);
    });

    it('should call NguoiDung query and add missing value', () => {
      const luanChuyen: ILuanChuyen = { id: 27337 };
      const nguoiGui: INguoiDung = { id: 27009 };
      luanChuyen.nguoiGui = nguoiGui;
      const nguoiNhan: INguoiDung = { id: 27009 };
      luanChuyen.nguoiNhan = nguoiNhan;

      const nguoiDungCollection: INguoiDung[] = [{ id: 27009 }];
      vitest.spyOn(nguoiDungService, 'query').mockReturnValue(of(new HttpResponse({ body: nguoiDungCollection })));
      const additionalNguoiDungs = [nguoiGui, nguoiNhan];
      const expectedCollection: INguoiDung[] = [...additionalNguoiDungs, ...nguoiDungCollection];
      vitest.spyOn(nguoiDungService, 'addNguoiDungToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ luanChuyen });
      comp.ngOnInit();

      expect(nguoiDungService.query).toHaveBeenCalled();
      expect(nguoiDungService.addNguoiDungToCollectionIfMissing).toHaveBeenCalledWith(
        nguoiDungCollection,
        ...additionalNguoiDungs.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.nguoiDungsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const luanChuyen: ILuanChuyen = { id: 27337 };
      const vanBan: IVanBan = { id: 14904 };
      luanChuyen.vanBan = vanBan;
      const nguoiGui: INguoiDung = { id: 27009 };
      luanChuyen.nguoiGui = nguoiGui;
      const nguoiNhan: INguoiDung = { id: 27009 };
      luanChuyen.nguoiNhan = nguoiNhan;

      activatedRoute.data = of({ luanChuyen });
      comp.ngOnInit();

      expect(comp.vanBansSharedCollection()).toContainEqual(vanBan);
      expect(comp.nguoiDungsSharedCollection()).toContainEqual(nguoiGui);
      expect(comp.nguoiDungsSharedCollection()).toContainEqual(nguoiNhan);
      expect(comp.luanChuyen).toEqual(luanChuyen);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ILuanChuyen>();
      const luanChuyen = { id: 22066 };
      vitest.spyOn(luanChuyenFormService, 'getLuanChuyen').mockReturnValue(luanChuyen);
      vitest.spyOn(luanChuyenService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ luanChuyen });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(luanChuyen);
      saveSubject.complete();

      // THEN
      expect(luanChuyenFormService.getLuanChuyen).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(luanChuyenService.update).toHaveBeenCalledWith(expect.objectContaining(luanChuyen));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ILuanChuyen>();
      const luanChuyen = { id: 22066 };
      vitest.spyOn(luanChuyenFormService, 'getLuanChuyen').mockReturnValue({ id: null });
      vitest.spyOn(luanChuyenService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ luanChuyen: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(luanChuyen);
      saveSubject.complete();

      // THEN
      expect(luanChuyenFormService.getLuanChuyen).toHaveBeenCalled();
      expect(luanChuyenService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ILuanChuyen>();
      const luanChuyen = { id: 22066 };
      vitest.spyOn(luanChuyenService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ luanChuyen });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(luanChuyenService.update).toHaveBeenCalled();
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
