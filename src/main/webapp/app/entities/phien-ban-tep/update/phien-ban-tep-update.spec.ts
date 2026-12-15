import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { TepVanBanService } from 'app/entities/tep-van-ban/service/tep-van-ban.service';
import { ITepVanBan } from 'app/entities/tep-van-ban/tep-van-ban.model';
import { IPhienBanTep } from '../phien-ban-tep.model';
import { PhienBanTepService } from '../service/phien-ban-tep.service';

import { PhienBanTepFormService } from './phien-ban-tep-form.service';
import { PhienBanTepUpdate } from './phien-ban-tep-update';

describe('PhienBanTep Management Update Component', () => {
  let comp: PhienBanTepUpdate;
  let fixture: ComponentFixture<PhienBanTepUpdate>;
  let activatedRoute: ActivatedRoute;
  let phienBanTepFormService: PhienBanTepFormService;
  let phienBanTepService: PhienBanTepService;
  let tepVanBanService: TepVanBanService;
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

    fixture = TestBed.createComponent(PhienBanTepUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    phienBanTepFormService = TestBed.inject(PhienBanTepFormService);
    phienBanTepService = TestBed.inject(PhienBanTepService);
    tepVanBanService = TestBed.inject(TepVanBanService);
    nguoiDungService = TestBed.inject(NguoiDungService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call TepVanBan query and add missing value', () => {
      const phienBanTep: IPhienBanTep = { id: 32101 };
      const tepVanBan: ITepVanBan = { id: 29700 };
      phienBanTep.tepVanBan = tepVanBan;

      const tepVanBanCollection: ITepVanBan[] = [{ id: 29700 }];
      vitest.spyOn(tepVanBanService, 'query').mockReturnValue(of(new HttpResponse({ body: tepVanBanCollection })));
      const additionalTepVanBans = [tepVanBan];
      const expectedCollection: ITepVanBan[] = [...additionalTepVanBans, ...tepVanBanCollection];
      vitest.spyOn(tepVanBanService, 'addTepVanBanToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ phienBanTep });
      comp.ngOnInit();

      expect(tepVanBanService.query).toHaveBeenCalled();
      expect(tepVanBanService.addTepVanBanToCollectionIfMissing).toHaveBeenCalledWith(
        tepVanBanCollection,
        ...additionalTepVanBans.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.tepVanBansSharedCollection()).toEqual(expectedCollection);
    });

    it('should call NguoiDung query and add missing value', () => {
      const phienBanTep: IPhienBanTep = { id: 32101 };
      const nguoiTao: INguoiDung = { id: 27009 };
      phienBanTep.nguoiTao = nguoiTao;

      const nguoiDungCollection: INguoiDung[] = [{ id: 27009 }];
      vitest.spyOn(nguoiDungService, 'query').mockReturnValue(of(new HttpResponse({ body: nguoiDungCollection })));
      const additionalNguoiDungs = [nguoiTao];
      const expectedCollection: INguoiDung[] = [...additionalNguoiDungs, ...nguoiDungCollection];
      vitest.spyOn(nguoiDungService, 'addNguoiDungToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ phienBanTep });
      comp.ngOnInit();

      expect(nguoiDungService.query).toHaveBeenCalled();
      expect(nguoiDungService.addNguoiDungToCollectionIfMissing).toHaveBeenCalledWith(
        nguoiDungCollection,
        ...additionalNguoiDungs.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.nguoiDungsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const phienBanTep: IPhienBanTep = { id: 32101 };
      const tepVanBan: ITepVanBan = { id: 29700 };
      phienBanTep.tepVanBan = tepVanBan;
      const nguoiTao: INguoiDung = { id: 27009 };
      phienBanTep.nguoiTao = nguoiTao;

      activatedRoute.data = of({ phienBanTep });
      comp.ngOnInit();

      expect(comp.tepVanBansSharedCollection()).toContainEqual(tepVanBan);
      expect(comp.nguoiDungsSharedCollection()).toContainEqual(nguoiTao);
      expect(comp.phienBanTep).toEqual(phienBanTep);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IPhienBanTep>();
      const phienBanTep = { id: 10127 };
      vitest.spyOn(phienBanTepFormService, 'getPhienBanTep').mockReturnValue(phienBanTep);
      vitest.spyOn(phienBanTepService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ phienBanTep });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(phienBanTep);
      saveSubject.complete();

      // THEN
      expect(phienBanTepFormService.getPhienBanTep).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(phienBanTepService.update).toHaveBeenCalledWith(expect.objectContaining(phienBanTep));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IPhienBanTep>();
      const phienBanTep = { id: 10127 };
      vitest.spyOn(phienBanTepFormService, 'getPhienBanTep').mockReturnValue({ id: null });
      vitest.spyOn(phienBanTepService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ phienBanTep: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(phienBanTep);
      saveSubject.complete();

      // THEN
      expect(phienBanTepFormService.getPhienBanTep).toHaveBeenCalled();
      expect(phienBanTepService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IPhienBanTep>();
      const phienBanTep = { id: 10127 };
      vitest.spyOn(phienBanTepService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ phienBanTep });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(phienBanTepService.update).toHaveBeenCalled();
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
  });
});
