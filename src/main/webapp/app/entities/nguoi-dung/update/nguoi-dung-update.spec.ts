import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IChucVu } from 'app/entities/chuc-vu/chuc-vu.model';
import { ChucVuService } from 'app/entities/chuc-vu/service/chuc-vu.service';
import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { DonViService } from 'app/entities/don-vi/service/don-vi.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { INguoiDung } from '../nguoi-dung.model';
import { NguoiDungService } from '../service/nguoi-dung.service';

import { NguoiDungFormService } from './nguoi-dung-form.service';
import { NguoiDungUpdate } from './nguoi-dung-update';

describe('NguoiDung Management Update Component', () => {
  let comp: NguoiDungUpdate;
  let fixture: ComponentFixture<NguoiDungUpdate>;
  let activatedRoute: ActivatedRoute;
  let nguoiDungFormService: NguoiDungFormService;
  let nguoiDungService: NguoiDungService;
  let userService: UserService;
  let donViService: DonViService;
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

    fixture = TestBed.createComponent(NguoiDungUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    nguoiDungFormService = TestBed.inject(NguoiDungFormService);
    nguoiDungService = TestBed.inject(NguoiDungService);
    userService = TestBed.inject(UserService);
    donViService = TestBed.inject(DonViService);
    chucVuService = TestBed.inject(ChucVuService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call User query and add missing value', () => {
      const nguoiDung: INguoiDung = { id: 29205 };
      const user: IUser = { id: 3944 };
      nguoiDung.user = user;

      const userCollection: IUser[] = [{ id: 3944 }];
      vitest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [user];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      vitest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ nguoiDung });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usersSharedCollection()).toEqual(expectedCollection);
    });

    it('should call DonVi query and add missing value', () => {
      const nguoiDung: INguoiDung = { id: 29205 };
      const donVi: IDonVi = { id: 7409 };
      nguoiDung.donVi = donVi;

      const donViCollection: IDonVi[] = [{ id: 7409 }];
      vitest.spyOn(donViService, 'query').mockReturnValue(of(new HttpResponse({ body: donViCollection })));
      const additionalDonVis = [donVi];
      const expectedCollection: IDonVi[] = [...additionalDonVis, ...donViCollection];
      vitest.spyOn(donViService, 'addDonViToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ nguoiDung });
      comp.ngOnInit();

      expect(donViService.query).toHaveBeenCalled();
      expect(donViService.addDonViToCollectionIfMissing).toHaveBeenCalledWith(
        donViCollection,
        ...additionalDonVis.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.donVisSharedCollection()).toEqual(expectedCollection);
    });

    it('should call ChucVu query and add missing value', () => {
      const nguoiDung: INguoiDung = { id: 29205 };
      const chucVu: IChucVu = { id: 7361 };
      nguoiDung.chucVu = chucVu;

      const chucVuCollection: IChucVu[] = [{ id: 7361 }];
      vitest.spyOn(chucVuService, 'query').mockReturnValue(of(new HttpResponse({ body: chucVuCollection })));
      const additionalChucVus = [chucVu];
      const expectedCollection: IChucVu[] = [...additionalChucVus, ...chucVuCollection];
      vitest.spyOn(chucVuService, 'addChucVuToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ nguoiDung });
      comp.ngOnInit();

      expect(chucVuService.query).toHaveBeenCalled();
      expect(chucVuService.addChucVuToCollectionIfMissing).toHaveBeenCalledWith(
        chucVuCollection,
        ...additionalChucVus.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.chucVusSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const nguoiDung: INguoiDung = { id: 29205 };
      const user: IUser = { id: 3944 };
      nguoiDung.user = user;
      const donVi: IDonVi = { id: 7409 };
      nguoiDung.donVi = donVi;
      const chucVu: IChucVu = { id: 7361 };
      nguoiDung.chucVu = chucVu;

      activatedRoute.data = of({ nguoiDung });
      comp.ngOnInit();

      expect(comp.usersSharedCollection()).toContainEqual(user);
      expect(comp.donVisSharedCollection()).toContainEqual(donVi);
      expect(comp.chucVusSharedCollection()).toContainEqual(chucVu);
      expect(comp.nguoiDung).toEqual(nguoiDung);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<INguoiDung>();
      const nguoiDung = { id: 27009 };
      vitest.spyOn(nguoiDungFormService, 'getNguoiDung').mockReturnValue(nguoiDung);
      vitest.spyOn(nguoiDungService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ nguoiDung });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(nguoiDung);
      saveSubject.complete();

      // THEN
      expect(nguoiDungFormService.getNguoiDung).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(nguoiDungService.update).toHaveBeenCalledWith(expect.objectContaining(nguoiDung));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<INguoiDung>();
      const nguoiDung = { id: 27009 };
      vitest.spyOn(nguoiDungFormService, 'getNguoiDung').mockReturnValue({ id: null });
      vitest.spyOn(nguoiDungService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ nguoiDung: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(nguoiDung);
      saveSubject.complete();

      // THEN
      expect(nguoiDungFormService.getNguoiDung).toHaveBeenCalled();
      expect(nguoiDungService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<INguoiDung>();
      const nguoiDung = { id: 27009 };
      vitest.spyOn(nguoiDungService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ nguoiDung });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(nguoiDungService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUser', () => {
      it('should forward to userService', () => {
        const entity = { id: 3944 };
        const entity2 = { id: 6275 };
        vitest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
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

    describe('compareChucVu', () => {
      it('should forward to chucVuService', () => {
        const entity = { id: 7361 };
        const entity2 = { id: 20714 };
        vitest.spyOn(chucVuService, 'compareChucVu');
        comp.compareChucVu(entity, entity2);
        expect(chucVuService.compareChucVu).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
