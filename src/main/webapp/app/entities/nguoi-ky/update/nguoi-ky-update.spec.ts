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
import { INguoiKy } from '../nguoi-ky.model';
import { NguoiKyService } from '../service/nguoi-ky.service';

import { NguoiKyFormService } from './nguoi-ky-form.service';
import { NguoiKyUpdate } from './nguoi-ky-update';

describe('NguoiKy Management Update Component', () => {
  let comp: NguoiKyUpdate;
  let fixture: ComponentFixture<NguoiKyUpdate>;
  let activatedRoute: ActivatedRoute;
  let nguoiKyFormService: NguoiKyFormService;
  let nguoiKyService: NguoiKyService;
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

    fixture = TestBed.createComponent(NguoiKyUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    nguoiKyFormService = TestBed.inject(NguoiKyFormService);
    nguoiKyService = TestBed.inject(NguoiKyService);
    tepVanBanService = TestBed.inject(TepVanBanService);
    nguoiDungService = TestBed.inject(NguoiDungService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call TepVanBan query and add missing value', () => {
      const nguoiKy: INguoiKy = { id: 10273 };
      const tepVanBan: ITepVanBan = { id: 29700 };
      nguoiKy.tepVanBan = tepVanBan;

      const tepVanBanCollection: ITepVanBan[] = [{ id: 29700 }];
      vitest.spyOn(tepVanBanService, 'query').mockReturnValue(of(new HttpResponse({ body: tepVanBanCollection })));
      const additionalTepVanBans = [tepVanBan];
      const expectedCollection: ITepVanBan[] = [...additionalTepVanBans, ...tepVanBanCollection];
      vitest.spyOn(tepVanBanService, 'addTepVanBanToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ nguoiKy });
      comp.ngOnInit();

      expect(tepVanBanService.query).toHaveBeenCalled();
      expect(tepVanBanService.addTepVanBanToCollectionIfMissing).toHaveBeenCalledWith(
        tepVanBanCollection,
        ...additionalTepVanBans.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.tepVanBansSharedCollection()).toEqual(expectedCollection);
    });

    it('should call NguoiDung query and add missing value', () => {
      const nguoiKy: INguoiKy = { id: 10273 };
      const nguoiDung: INguoiDung = { id: 27009 };
      nguoiKy.nguoiDung = nguoiDung;

      const nguoiDungCollection: INguoiDung[] = [{ id: 27009 }];
      vitest.spyOn(nguoiDungService, 'query').mockReturnValue(of(new HttpResponse({ body: nguoiDungCollection })));
      const additionalNguoiDungs = [nguoiDung];
      const expectedCollection: INguoiDung[] = [...additionalNguoiDungs, ...nguoiDungCollection];
      vitest.spyOn(nguoiDungService, 'addNguoiDungToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ nguoiKy });
      comp.ngOnInit();

      expect(nguoiDungService.query).toHaveBeenCalled();
      expect(nguoiDungService.addNguoiDungToCollectionIfMissing).toHaveBeenCalledWith(
        nguoiDungCollection,
        ...additionalNguoiDungs.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.nguoiDungsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const nguoiKy: INguoiKy = { id: 10273 };
      const tepVanBan: ITepVanBan = { id: 29700 };
      nguoiKy.tepVanBan = tepVanBan;
      const nguoiDung: INguoiDung = { id: 27009 };
      nguoiKy.nguoiDung = nguoiDung;

      activatedRoute.data = of({ nguoiKy });
      comp.ngOnInit();

      expect(comp.tepVanBansSharedCollection()).toContainEqual(tepVanBan);
      expect(comp.nguoiDungsSharedCollection()).toContainEqual(nguoiDung);
      expect(comp.nguoiKy).toEqual(nguoiKy);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<INguoiKy>();
      const nguoiKy = { id: 27850 };
      vitest.spyOn(nguoiKyFormService, 'getNguoiKy').mockReturnValue(nguoiKy);
      vitest.spyOn(nguoiKyService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ nguoiKy });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(nguoiKy);
      saveSubject.complete();

      // THEN
      expect(nguoiKyFormService.getNguoiKy).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(nguoiKyService.update).toHaveBeenCalledWith(expect.objectContaining(nguoiKy));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<INguoiKy>();
      const nguoiKy = { id: 27850 };
      vitest.spyOn(nguoiKyFormService, 'getNguoiKy').mockReturnValue({ id: null });
      vitest.spyOn(nguoiKyService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ nguoiKy: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(nguoiKy);
      saveSubject.complete();

      // THEN
      expect(nguoiKyFormService.getNguoiKy).toHaveBeenCalled();
      expect(nguoiKyService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<INguoiKy>();
      const nguoiKy = { id: 27850 };
      vitest.spyOn(nguoiKyService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ nguoiKy });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(nguoiKyService.update).toHaveBeenCalled();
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
