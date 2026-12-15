import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ITepVanBan } from '../tep-van-ban.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../tep-van-ban.test-samples';

import { TepVanBanService } from './tep-van-ban.service';

const requireRestSample: ITepVanBan = {
  ...sampleWithRequiredData,
};

describe('TepVanBan Service', () => {
  let service: TepVanBanService;
  let httpMock: HttpTestingController;
  let expectedResult: ITepVanBan | ITepVanBan[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(TepVanBanService);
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

    it('should create a TepVanBan', () => {
      const tepVanBan = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(tepVanBan).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a TepVanBan', () => {
      const tepVanBan = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(tepVanBan).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a TepVanBan', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of TepVanBan', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a TepVanBan', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addTepVanBanToCollectionIfMissing', () => {
      it('should add a TepVanBan to an empty array', () => {
        const tepVanBan: ITepVanBan = sampleWithRequiredData;
        expectedResult = service.addTepVanBanToCollectionIfMissing([], tepVanBan);
        expect(expectedResult).toEqual([tepVanBan]);
      });

      it('should not add a TepVanBan to an array that contains it', () => {
        const tepVanBan: ITepVanBan = sampleWithRequiredData;
        const tepVanBanCollection: ITepVanBan[] = [
          {
            ...tepVanBan,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTepVanBanToCollectionIfMissing(tepVanBanCollection, tepVanBan);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a TepVanBan to an array that doesn't contain it", () => {
        const tepVanBan: ITepVanBan = sampleWithRequiredData;
        const tepVanBanCollection: ITepVanBan[] = [sampleWithPartialData];
        expectedResult = service.addTepVanBanToCollectionIfMissing(tepVanBanCollection, tepVanBan);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(tepVanBan);
      });

      it('should add only unique TepVanBan to an array', () => {
        const tepVanBanArray: ITepVanBan[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const tepVanBanCollection: ITepVanBan[] = [sampleWithRequiredData];
        expectedResult = service.addTepVanBanToCollectionIfMissing(tepVanBanCollection, ...tepVanBanArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const tepVanBan: ITepVanBan = sampleWithRequiredData;
        const tepVanBan2: ITepVanBan = sampleWithPartialData;
        expectedResult = service.addTepVanBanToCollectionIfMissing([], tepVanBan, tepVanBan2);
        expect(expectedResult).toEqual([tepVanBan, tepVanBan2]);
      });

      it('should accept null and undefined values', () => {
        const tepVanBan: ITepVanBan = sampleWithRequiredData;
        expectedResult = service.addTepVanBanToCollectionIfMissing([], null, tepVanBan, undefined);
        expect(expectedResult).toEqual([tepVanBan]);
      });

      it('should return initial array if no TepVanBan is added', () => {
        const tepVanBanCollection: ITepVanBan[] = [sampleWithRequiredData];
        expectedResult = service.addTepVanBanToCollectionIfMissing(tepVanBanCollection, undefined, null);
        expect(expectedResult).toEqual(tepVanBanCollection);
      });
    });

    describe('compareTepVanBan', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTepVanBan(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 29700 };
        const entity2 = null;

        const compareResult1 = service.compareTepVanBan(entity1, entity2);
        const compareResult2 = service.compareTepVanBan(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 29700 };
        const entity2 = { id: 30675 };

        const compareResult1 = service.compareTepVanBan(entity1, entity2);
        const compareResult2 = service.compareTepVanBan(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 29700 };
        const entity2 = { id: 29700 };

        const compareResult1 = service.compareTepVanBan(entity1, entity2);
        const compareResult2 = service.compareTepVanBan(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
