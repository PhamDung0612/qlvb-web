import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IChungThuSo } from 'app/entities/chung-thu-so/chung-thu-so.model';
import { ChungThuSoService } from 'app/entities/chung-thu-so/service/chung-thu-so.service';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { TepVanBanService } from 'app/entities/tep-van-ban/service/tep-van-ban.service';
import { ITepVanBan } from 'app/entities/tep-van-ban/tep-van-ban.model';
import { ILichSuKy } from '../lich-su-ky.model';
import { LichSuKyService } from '../service/lich-su-ky.service';

import { LichSuKyFormService } from './lich-su-ky-form.service';
import { LichSuKyUpdate } from './lich-su-ky-update';

describe('LichSuKy Management Update Component', () => {
  let comp: LichSuKyUpdate;
  let fixture: ComponentFixture<LichSuKyUpdate>;
  let activatedRoute: ActivatedRoute;
  let lichSuKyFormService: LichSuKyFormService;
  let lichSuKyService: LichSuKyService;
  let tepVanBanService: TepVanBanService;
  let nguoiDungService: NguoiDungService;
  let chungThuSoService: ChungThuSoService;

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

    fixture = TestBed.createComponent(LichSuKyUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    lichSuKyFormService = TestBed.inject(LichSuKyFormService);
    lichSuKyService = TestBed.inject(LichSuKyService);
    tepVanBanService = TestBed.inject(TepVanBanService);
    nguoiDungService = TestBed.inject(NguoiDungService);
    chungThuSoService = TestBed.inject(ChungThuSoService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call TepVanBan query and add missing value', () => {
      const lichSuKy: ILichSuKy = { id: 3441 };
      const tepVanBan: ITepVanBan = { id: 29700 };
      lichSuKy.tepVanBan = tepVanBan;

      const tepVanBanCollection: ITepVanBan[] = [{ id: 29700 }];
      vitest.spyOn(tepVanBanService, 'query').mockReturnValue(of(new HttpResponse({ body: tepVanBanCollection })));
      const additionalTepVanBans = [tepVanBan];
      const expectedCollection: ITepVanBan[] = [...additionalTepVanBans, ...tepVanBanCollection];
      vitest.spyOn(tepVanBanService, 'addTepVanBanToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ lichSuKy });
      comp.ngOnInit();

      expect(tepVanBanService.query).toHaveBeenCalled();
      expect(tepVanBanService.addTepVanBanToCollectionIfMissing).toHaveBeenCalledWith(
        tepVanBanCollection,
        ...additionalTepVanBans.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.tepVanBansSharedCollection()).toEqual(expectedCollection);
    });

    it('should call NguoiDung query and add missing value', () => {
      const lichSuKy: ILichSuKy = { id: 3441 };
      const nguoiDung: INguoiDung = { id: 27009 };
      lichSuKy.nguoiDung = nguoiDung;

      const nguoiDungCollection: INguoiDung[] = [{ id: 27009 }];
      vitest.spyOn(nguoiDungService, 'query').mockReturnValue(of(new HttpResponse({ body: nguoiDungCollection })));
      const additionalNguoiDungs = [nguoiDung];
      const expectedCollection: INguoiDung[] = [...additionalNguoiDungs, ...nguoiDungCollection];
      vitest.spyOn(nguoiDungService, 'addNguoiDungToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ lichSuKy });
      comp.ngOnInit();

      expect(nguoiDungService.query).toHaveBeenCalled();
      expect(nguoiDungService.addNguoiDungToCollectionIfMissing).toHaveBeenCalledWith(
        nguoiDungCollection,
        ...additionalNguoiDungs.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.nguoiDungsSharedCollection()).toEqual(expectedCollection);
    });

    it('should call ChungThuSo query and add missing value', () => {
      const lichSuKy: ILichSuKy = { id: 3441 };
      const chungThuSo: IChungThuSo = { id: 4600 };
      lichSuKy.chungThuSo = chungThuSo;

      const chungThuSoCollection: IChungThuSo[] = [{ id: 4600 }];
      vitest.spyOn(chungThuSoService, 'query').mockReturnValue(of(new HttpResponse({ body: chungThuSoCollection })));
      const additionalChungThuSos = [chungThuSo];
      const expectedCollection: IChungThuSo[] = [...additionalChungThuSos, ...chungThuSoCollection];
      vitest.spyOn(chungThuSoService, 'addChungThuSoToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ lichSuKy });
      comp.ngOnInit();

      expect(chungThuSoService.query).toHaveBeenCalled();
      expect(chungThuSoService.addChungThuSoToCollectionIfMissing).toHaveBeenCalledWith(
        chungThuSoCollection,
        ...additionalChungThuSos.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.chungThuSosSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const lichSuKy: ILichSuKy = { id: 3441 };
      const tepVanBan: ITepVanBan = { id: 29700 };
      lichSuKy.tepVanBan = tepVanBan;
      const nguoiDung: INguoiDung = { id: 27009 };
      lichSuKy.nguoiDung = nguoiDung;
      const chungThuSo: IChungThuSo = { id: 4600 };
      lichSuKy.chungThuSo = chungThuSo;

      activatedRoute.data = of({ lichSuKy });
      comp.ngOnInit();

      expect(comp.tepVanBansSharedCollection()).toContainEqual(tepVanBan);
      expect(comp.nguoiDungsSharedCollection()).toContainEqual(nguoiDung);
      expect(comp.chungThuSosSharedCollection()).toContainEqual(chungThuSo);
      expect(comp.lichSuKy).toEqual(lichSuKy);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ILichSuKy>();
      const lichSuKy = { id: 2821 };
      vitest.spyOn(lichSuKyFormService, 'getLichSuKy').mockReturnValue(lichSuKy);
      vitest.spyOn(lichSuKyService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ lichSuKy });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(lichSuKy);
      saveSubject.complete();

      // THEN
      expect(lichSuKyFormService.getLichSuKy).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(lichSuKyService.update).toHaveBeenCalledWith(expect.objectContaining(lichSuKy));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ILichSuKy>();
      const lichSuKy = { id: 2821 };
      vitest.spyOn(lichSuKyFormService, 'getLichSuKy').mockReturnValue({ id: null });
      vitest.spyOn(lichSuKyService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ lichSuKy: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(lichSuKy);
      saveSubject.complete();

      // THEN
      expect(lichSuKyFormService.getLichSuKy).toHaveBeenCalled();
      expect(lichSuKyService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ILichSuKy>();
      const lichSuKy = { id: 2821 };
      vitest.spyOn(lichSuKyService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ lichSuKy });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(lichSuKyService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareTepVanBan', () => {
      it('should forward to tepVanBanService', () => {
        const entity = { id: 29700 };
        const entity2 = { id: 30675 };
        vitest.spyOn(tepVanBanService, 'compareTepVanBan');
        comp.compareTepVanBan(entity, entity2);
        expect(tepVanBanService.compareTepVanBan).toHaveBeenCalledWith(entity, entity2);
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

    describe('compareChungThuSo', () => {
      it('should forward to chungThuSoService', () => {
        const entity = { id: 4600 };
        const entity2 = { id: 16328 };
        vitest.spyOn(chungThuSoService, 'compareChungThuSo');
        comp.compareChungThuSo(entity, entity2);
        expect(chungThuSoService.compareChungThuSo).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
