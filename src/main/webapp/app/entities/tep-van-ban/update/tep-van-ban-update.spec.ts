import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { VanBanService } from 'app/entities/van-ban/service/van-ban.service';
import { IVanBan } from 'app/entities/van-ban/van-ban.model';
import { TepVanBanService } from '../service/tep-van-ban.service';
import { ITepVanBan } from '../tep-van-ban.model';

import { TepVanBanFormService } from './tep-van-ban-form.service';
import { TepVanBanUpdate } from './tep-van-ban-update';

describe('TepVanBan Management Update Component', () => {
  let comp: TepVanBanUpdate;
  let fixture: ComponentFixture<TepVanBanUpdate>;
  let activatedRoute: ActivatedRoute;
  let tepVanBanFormService: TepVanBanFormService;
  let tepVanBanService: TepVanBanService;
  let vanBanService: VanBanService;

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

    fixture = TestBed.createComponent(TepVanBanUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    tepVanBanFormService = TestBed.inject(TepVanBanFormService);
    tepVanBanService = TestBed.inject(TepVanBanService);
    vanBanService = TestBed.inject(VanBanService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call VanBan query and add missing value', () => {
      const tepVanBan: ITepVanBan = { id: 30675 };
      const vanBan: IVanBan = { id: 14904 };
      tepVanBan.vanBan = vanBan;

      const vanBanCollection: IVanBan[] = [{ id: 14904 }];
      vitest.spyOn(vanBanService, 'query').mockReturnValue(of(new HttpResponse({ body: vanBanCollection })));
      const additionalVanBans = [vanBan];
      const expectedCollection: IVanBan[] = [...additionalVanBans, ...vanBanCollection];
      vitest.spyOn(vanBanService, 'addVanBanToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ tepVanBan });
      comp.ngOnInit();

      expect(vanBanService.query).toHaveBeenCalled();
      expect(vanBanService.addVanBanToCollectionIfMissing).toHaveBeenCalledWith(
        vanBanCollection,
        ...additionalVanBans.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.vanBansSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const tepVanBan: ITepVanBan = { id: 30675 };
      const vanBan: IVanBan = { id: 14904 };
      tepVanBan.vanBan = vanBan;

      activatedRoute.data = of({ tepVanBan });
      comp.ngOnInit();

      expect(comp.vanBansSharedCollection()).toContainEqual(vanBan);
      expect(comp.tepVanBan).toEqual(tepVanBan);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITepVanBan>();
      const tepVanBan = { id: 29700 };
      vitest.spyOn(tepVanBanFormService, 'getTepVanBan').mockReturnValue(tepVanBan);
      vitest.spyOn(tepVanBanService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tepVanBan });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tepVanBan);
      saveSubject.complete();

      // THEN
      expect(tepVanBanFormService.getTepVanBan).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(tepVanBanService.update).toHaveBeenCalledWith(expect.objectContaining(tepVanBan));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITepVanBan>();
      const tepVanBan = { id: 29700 };
      vitest.spyOn(tepVanBanFormService, 'getTepVanBan').mockReturnValue({ id: null });
      vitest.spyOn(tepVanBanService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tepVanBan: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tepVanBan);
      saveSubject.complete();

      // THEN
      expect(tepVanBanFormService.getTepVanBan).toHaveBeenCalled();
      expect(tepVanBanService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ITepVanBan>();
      const tepVanBan = { id: 29700 };
      vitest.spyOn(tepVanBanService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tepVanBan });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(tepVanBanService.update).toHaveBeenCalled();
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
  });
});
