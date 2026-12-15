import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { INguoiKy } from '../nguoi-ky.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../nguoi-ky.test-samples';

import { NguoiKyService, RestNguoiKy } from './nguoi-ky.service';

const requireRestSample: RestNguoiKy = {
  ...sampleWithRequiredData,
  thoiGianThietLap: sampleWithRequiredData.thoiGianThietLap?.toJSON(),
  thoiGianKy: sampleWithRequiredData.thoiGianKy?.toJSON(),
};

describe('NguoiKy Service', () => {
  let service: NguoiKyService;
  let httpMock: HttpTestingController;
  let expectedResult: INguoiKy | INguoiKy[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(NguoiKyService);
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

    it('should create a NguoiKy', () => {
      const nguoiKy = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(nguoiKy).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a NguoiKy', () => {
      const nguoiKy = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(nguoiKy).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a NguoiKy', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of NguoiKy', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a NguoiKy', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addNguoiKyToCollectionIfMissing', () => {
      it('should add a NguoiKy to an empty array', () => {
        const nguoiKy: INguoiKy = sampleWithRequiredData;
        expectedResult = service.addNguoiKyToCollectionIfMissing([], nguoiKy);
        expect(expectedResult).toEqual([nguoiKy]);
      });

      it('should not add a NguoiKy to an array that contains it', () => {
        const nguoiKy: INguoiKy = sampleWithRequiredData;
        const nguoiKyCollection: INguoiKy[] = [
          {
            ...nguoiKy,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addNguoiKyToCollectionIfMissing(nguoiKyCollection, nguoiKy);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a NguoiKy to an array that doesn't contain it", () => {
        const nguoiKy: INguoiKy = sampleWithRequiredData;
        const nguoiKyCollection: INguoiKy[] = [sampleWithPartialData];
        expectedResult = service.addNguoiKyToCollectionIfMissing(nguoiKyCollection, nguoiKy);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(nguoiKy);
      });

      it('should add only unique NguoiKy to an array', () => {
        const nguoiKyArray: INguoiKy[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const nguoiKyCollection: INguoiKy[] = [sampleWithRequiredData];
        expectedResult = service.addNguoiKyToCollectionIfMissing(nguoiKyCollection, ...nguoiKyArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const nguoiKy: INguoiKy = sampleWithRequiredData;
        const nguoiKy2: INguoiKy = sampleWithPartialData;
        expectedResult = service.addNguoiKyToCollectionIfMissing([], nguoiKy, nguoiKy2);
        expect(expectedResult).toEqual([nguoiKy, nguoiKy2]);
      });

      it('should accept null and undefined values', () => {
        const nguoiKy: INguoiKy = sampleWithRequiredData;
        expectedResult = service.addNguoiKyToCollectionIfMissing([], null, nguoiKy, undefined);
        expect(expectedResult).toEqual([nguoiKy]);
      });

      it('should return initial array if no NguoiKy is added', () => {
        const nguoiKyCollection: INguoiKy[] = [sampleWithRequiredData];
        expectedResult = service.addNguoiKyToCollectionIfMissing(nguoiKyCollection, undefined, null);
        expect(expectedResult).toEqual(nguoiKyCollection);
      });
    });

    describe('compareNguoiKy', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareNguoiKy(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 27850 };
        const entity2 = null;

        const compareResult1 = service.compareNguoiKy(entity1, entity2);
        const compareResult2 = service.compareNguoiKy(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 27850 };
        const entity2 = { id: 10273 };

        const compareResult1 = service.compareNguoiKy(entity1, entity2);
        const compareResult2 = service.compareNguoiKy(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 27850 };
        const entity2 = { id: 27850 };

        const compareResult1 = service.compareNguoiKy(entity1, entity2);
        const compareResult2 = service.compareNguoiKy(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
