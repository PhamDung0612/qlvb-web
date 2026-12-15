import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ILuanChuyen } from '../luan-chuyen.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../luan-chuyen.test-samples';

import { LuanChuyenService, RestLuanChuyen } from './luan-chuyen.service';

const requireRestSample: RestLuanChuyen = {
  ...sampleWithRequiredData,
  thoiGian: sampleWithRequiredData.thoiGian?.toJSON(),
  thoiGianXem: sampleWithRequiredData.thoiGianXem?.toJSON(),
  thoiGianXuLy: sampleWithRequiredData.thoiGianXuLy?.toJSON(),
};

describe('LuanChuyen Service', () => {
  let service: LuanChuyenService;
  let httpMock: HttpTestingController;
  let expectedResult: ILuanChuyen | ILuanChuyen[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(LuanChuyenService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a LuanChuyen', () => {
      const luanChuyen = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(luanChuyen).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a LuanChuyen', () => {
      const luanChuyen = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(luanChuyen).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a LuanChuyen', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of LuanChuyen', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a LuanChuyen', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addLuanChuyenToCollectionIfMissing', () => {
      it('should add a LuanChuyen to an empty array', () => {
        const luanChuyen: ILuanChuyen = sampleWithRequiredData;
        expectedResult = service.addLuanChuyenToCollectionIfMissing([], luanChuyen);
        expect(expectedResult).toEqual([luanChuyen]);
      });

      it('should not add a LuanChuyen to an array that contains it', () => {
        const luanChuyen: ILuanChuyen = sampleWithRequiredData;
        const luanChuyenCollection: ILuanChuyen[] = [
          {
            ...luanChuyen,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addLuanChuyenToCollectionIfMissing(luanChuyenCollection, luanChuyen);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a LuanChuyen to an array that doesn't contain it", () => {
        const luanChuyen: ILuanChuyen = sampleWithRequiredData;
        const luanChuyenCollection: ILuanChuyen[] = [sampleWithPartialData];
        expectedResult = service.addLuanChuyenToCollectionIfMissing(luanChuyenCollection, luanChuyen);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(luanChuyen);
      });

      it('should add only unique LuanChuyen to an array', () => {
        const luanChuyenArray: ILuanChuyen[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const luanChuyenCollection: ILuanChuyen[] = [sampleWithRequiredData];
        expectedResult = service.addLuanChuyenToCollectionIfMissing(luanChuyenCollection, ...luanChuyenArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const luanChuyen: ILuanChuyen = sampleWithRequiredData;
        const luanChuyen2: ILuanChuyen = sampleWithPartialData;
        expectedResult = service.addLuanChuyenToCollectionIfMissing([], luanChuyen, luanChuyen2);
        expect(expectedResult).toEqual([luanChuyen, luanChuyen2]);
      });

      it('should accept null and undefined values', () => {
        const luanChuyen: ILuanChuyen = sampleWithRequiredData;
        expectedResult = service.addLuanChuyenToCollectionIfMissing([], null, luanChuyen, undefined);
        expect(expectedResult).toEqual([luanChuyen]);
      });

      it('should return initial array if no LuanChuyen is added', () => {
        const luanChuyenCollection: ILuanChuyen[] = [sampleWithRequiredData];
        expectedResult = service.addLuanChuyenToCollectionIfMissing(luanChuyenCollection, undefined, null);
        expect(expectedResult).toEqual(luanChuyenCollection);
      });
    });

    describe('compareLuanChuyen', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareLuanChuyen(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 22066 };
        const entity2 = null;

        const compareResult1 = service.compareLuanChuyen(entity1, entity2);
        const compareResult2 = service.compareLuanChuyen(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 22066 };
        const entity2 = { id: 27337 };

        const compareResult1 = service.compareLuanChuyen(entity1, entity2);
        const compareResult2 = service.compareLuanChuyen(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 22066 };
        const entity2 = { id: 22066 };

        const compareResult1 = service.compareLuanChuyen(entity1, entity2);
        const compareResult2 = service.compareLuanChuyen(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
