import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IChucVu } from '../chuc-vu.model';
import { ChucVuService } from '../service/chuc-vu.service';

import { ChucVuFormService } from './chuc-vu-form.service';
import { ChucVuUpdate } from './chuc-vu-update';

describe('ChucVu Management Update Component', () => {
  let comp: ChucVuUpdate;
  let fixture: ComponentFixture<ChucVuUpdate>;
  let activatedRoute: ActivatedRoute;
  let chucVuFormService: ChucVuFormService;
  let chucVuService: ChucVuService;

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

    fixture = TestBed.createComponent(ChucVuUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    chucVuFormService = TestBed.inject(ChucVuFormService);
    chucVuService = TestBed.inject(ChucVuService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const chucVu: IChucVu = { id: 20714 };

      activatedRoute.data = of({ chucVu });
      comp.ngOnInit();

      expect(comp.chucVu).toEqual(chucVu);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IChucVu>();
      const chucVu = { id: 7361 };
      vitest.spyOn(chucVuFormService, 'getChucVu').mockReturnValue(chucVu);
      vitest.spyOn(chucVuService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chucVu });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(chucVu);
      saveSubject.complete();

      // THEN
      expect(chucVuFormService.getChucVu).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(chucVuService.update).toHaveBeenCalledWith(expect.objectContaining(chucVu));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IChucVu>();
      const chucVu = { id: 7361 };
      vitest.spyOn(chucVuFormService, 'getChucVu').mockReturnValue({ id: null });
      vitest.spyOn(chucVuService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chucVu: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(chucVu);
      saveSubject.complete();

      // THEN
      expect(chucVuFormService.getChucVu).toHaveBeenCalled();
      expect(chucVuService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IChucVu>();
      const chucVu = { id: 7361 };
      vitest.spyOn(chucVuService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chucVu });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(chucVuService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
