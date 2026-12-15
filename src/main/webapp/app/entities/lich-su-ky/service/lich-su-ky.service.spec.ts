import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ILichSuKy } from '../lich-su-ky.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../lich-su-ky.test-samples';

import { LichSuKyService, RestLichSuKy } from './lich-su-ky.service';

const requireRestSample: RestLichSuKy = {
  ...sampleWithRequiredData,
  thoiGian: sampleWithRequiredData.thoiGian?.toJSON(),
};

describe('LichSuKy Service', () => {
  let service: LichSuKyService;
  let httpMock: HttpTestingController;
  let expectedResult: ILichSuKy | ILichSuKy[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(LichSuKyService);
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

    it('should create a LichSuKy', () => {
      const lichSuKy = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(lichSuKy).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a LichSuKy', () => {
      const lichSuKy = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(lichSuKy).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a LichSuKy', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of LichSuKy', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a LichSuKy', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addLichSuKyToCollectionIfMissing', () => {
      it('should add a LichSuKy to an empty array', () => {
        const lichSuKy: ILichSuKy = sampleWithRequiredData;
        expectedResult = service.addLichSuKyToCollectionIfMissing([], lichSuKy);
        expect(expectedResult).toEqual([lichSuKy]);
      });

      it('should not add a LichSuKy to an array that contains it', () => {
        const lichSuKy: ILichSuKy = sampleWithRequiredData;
        const lichSuKyCollection: ILichSuKy[] = [
          {
            ...lichSuKy,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addLichSuKyToCollectionIfMissing(lichSuKyCollection, lichSuKy);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a LichSuKy to an array that doesn't contain it", () => {
        const lichSuKy: ILichSuKy = sampleWithRequiredData;
        const lichSuKyCollection: ILichSuKy[] = [sampleWithPartialData];
        expectedResult = service.addLichSuKyToCollectionIfMissing(lichSuKyCollection, lichSuKy);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(lichSuKy);
      });

      it('should add only unique LichSuKy to an array', () => {
        const lichSuKyArray: ILichSuKy[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const lichSuKyCollection: ILichSuKy[] = [sampleWithRequiredData];
        expectedResult = service.addLichSuKyToCollectionIfMissing(lichSuKyCollection, ...lichSuKyArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const lichSuKy: ILichSuKy = sampleWithRequiredData;
        const lichSuKy2: ILichSuKy = sampleWithPartialData;
        expectedResult = service.addLichSuKyToCollectionIfMissing([], lichSuKy, lichSuKy2);
        expect(expectedResult).toEqual([lichSuKy, lichSuKy2]);
      });

      it('should accept null and undefined values', () => {
        const lichSuKy: ILichSuKy = sampleWithRequiredData;
        expectedResult = service.addLichSuKyToCollectionIfMissing([], null, lichSuKy, undefined);
        expect(expectedResult).toEqual([lichSuKy]);
      });

      it('should return initial array if no LichSuKy is added', () => {
        const lichSuKyCollection: ILichSuKy[] = [sampleWithRequiredData];
        expectedResult = service.addLichSuKyToCollectionIfMissing(lichSuKyCollection, undefined, null);
        expect(expectedResult).toEqual(lichSuKyCollection);
      });
    });

    describe('compareLichSuKy', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareLichSuKy(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 2821 };
        const entity2 = null;

        const compareResult1 = service.compareLichSuKy(entity1, entity2);
        const compareResult2 = service.compareLichSuKy(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 2821 };
        const entity2 = { id: 3441 };

        const compareResult1 = service.compareLichSuKy(entity1, entity2);
        const compareResult2 = service.compareLichSuKy(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 2821 };
        const entity2 = { id: 2821 };

        const compareResult1 = service.compareLichSuKy(entity1, entity2);
        const compareResult2 = service.compareLichSuKy(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
