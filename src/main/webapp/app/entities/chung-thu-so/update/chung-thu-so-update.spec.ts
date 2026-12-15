import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { IChungThuSo } from '../chung-thu-so.model';
import { ChungThuSoService } from '../service/chung-thu-so.service';

import { ChungThuSoFormService } from './chung-thu-so-form.service';
import { ChungThuSoUpdate } from './chung-thu-so-update';

describe('ChungThuSo Management Update Component', () => {
  let comp: ChungThuSoUpdate;
  let fixture: ComponentFixture<ChungThuSoUpdate>;
  let activatedRoute: ActivatedRoute;
  let chungThuSoFormService: ChungThuSoFormService;
  let chungThuSoService: ChungThuSoService;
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

    fixture = TestBed.createComponent(ChungThuSoUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    chungThuSoFormService = TestBed.inject(ChungThuSoFormService);
    chungThuSoService = TestBed.inject(ChungThuSoService);
    nguoiDungService = TestBed.inject(NguoiDungService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call NguoiDung query and add missing value', () => {
      const chungThuSo: IChungThuSo = { id: 16328 };
      const nguoiDung: INguoiDung = { id: 27009 };
      chungThuSo.nguoiDung = nguoiDung;

      const nguoiDungCollection: INguoiDung[] = [{ id: 27009 }];
      vitest.spyOn(nguoiDungService, 'query').mockReturnValue(of(new HttpResponse({ body: nguoiDungCollection })));
      const additionalNguoiDungs = [nguoiDung];
      const expectedCollection: INguoiDung[] = [...additionalNguoiDungs, ...nguoiDungCollection];
      vitest.spyOn(nguoiDungService, 'addNguoiDungToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ chungThuSo });
      comp.ngOnInit();

      expect(nguoiDungService.query).toHaveBeenCalled();
      expect(nguoiDungService.addNguoiDungToCollectionIfMissing).toHaveBeenCalledWith(
        nguoiDungCollection,
        ...additionalNguoiDungs.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.nguoiDungsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const chungThuSo: IChungThuSo = { id: 16328 };
      const nguoiDung: INguoiDung = { id: 27009 };
      chungThuSo.nguoiDung = nguoiDung;

      activatedRoute.data = of({ chungThuSo });
      comp.ngOnInit();

      expect(comp.nguoiDungsSharedCollection()).toContainEqual(nguoiDung);
      expect(comp.chungThuSo).toEqual(chungThuSo);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IChungThuSo>();
      const chungThuSo = { id: 4600 };
      vitest.spyOn(chungThuSoFormService, 'getChungThuSo').mockReturnValue(chungThuSo);
      vitest.spyOn(chungThuSoService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chungThuSo });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(chungThuSo);
      saveSubject.complete();

      // THEN
      expect(chungThuSoFormService.getChungThuSo).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(chungThuSoService.update).toHaveBeenCalledWith(expect.objectContaining(chungThuSo));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IChungThuSo>();
      const chungThuSo = { id: 4600 };
      vitest.spyOn(chungThuSoFormService, 'getChungThuSo').mockReturnValue({ id: null });
      vitest.spyOn(chungThuSoService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chungThuSo: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(chungThuSo);
      saveSubject.complete();

      // THEN
      expect(chungThuSoFormService.getChungThuSo).toHaveBeenCalled();
      expect(chungThuSoService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IChungThuSo>();
      const chungThuSo = { id: 4600 };
      vitest.spyOn(chungThuSoService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chungThuSo });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(chungThuSoService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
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
