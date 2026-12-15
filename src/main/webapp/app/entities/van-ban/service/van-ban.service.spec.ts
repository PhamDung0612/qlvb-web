import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IVanBan } from '../van-ban.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../van-ban.test-samples';

import { RestVanBan, VanBanService } from './van-ban.service';

const requireRestSample: RestVanBan = {
  ...sampleWithRequiredData,
  hanXuLy: sampleWithRequiredData.hanXuLy?.format(DATE_FORMAT),
  ngayTao: sampleWithRequiredData.ngayTao?.toJSON(),
  ngayVanBan: sampleWithRequiredData.ngayVanBan?.format(DATE_FORMAT),
  ngayDen: sampleWithRequiredData.ngayDen?.format(DATE_FORMAT),
};

describe('VanBan Service', () => {
  let service: VanBanService;
  let httpMock: HttpTestingController;
  let expectedResult: IVanBan | IVanBan[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(VanBanService);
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

    it('should create a VanBan', () => {
      const vanBan = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(vanBan).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a VanBan', () => {
      const vanBan = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(vanBan).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a VanBan', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of VanBan', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a VanBan', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addVanBanToCollectionIfMissing', () => {
      it('should add a VanBan to an empty array', () => {
        const vanBan: IVanBan = sampleWithRequiredData;
        expectedResult = service.addVanBanToCollectionIfMissing([], vanBan);
        expect(expectedResult).toEqual([vanBan]);
      });

      it('should not add a VanBan to an array that contains it', () => {
        const vanBan: IVanBan = sampleWithRequiredData;
        const vanBanCollection: IVanBan[] = [
          {
            ...vanBan,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addVanBanToCollectionIfMissing(vanBanCollection, vanBan);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a VanBan to an array that doesn't contain it", () => {
        const vanBan: IVanBan = sampleWithRequiredData;
        const vanBanCollection: IVanBan[] = [sampleWithPartialData];
        expectedResult = service.addVanBanToCollectionIfMissing(vanBanCollection, vanBan);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(vanBan);
      });

      it('should add only unique VanBan to an array', () => {
        const vanBanArray: IVanBan[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const vanBanCollection: IVanBan[] = [sampleWithRequiredData];
        expectedResult = service.addVanBanToCollectionIfMissing(vanBanCollection, ...vanBanArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const vanBan: IVanBan = sampleWithRequiredData;
        const vanBan2: IVanBan = sampleWithPartialData;
        expectedResult = service.addVanBanToCollectionIfMissing([], vanBan, vanBan2);
        expect(expectedResult).toEqual([vanBan, vanBan2]);
      });

      it('should accept null and undefined values', () => {
        const vanBan: IVanBan = sampleWithRequiredData;
        expectedResult = service.addVanBanToCollectionIfMissing([], null, vanBan, undefined);
        expect(expectedResult).toEqual([vanBan]);
      });

      it('should return initial array if no VanBan is added', () => {
        const vanBanCollection: IVanBan[] = [sampleWithRequiredData];
        expectedResult = service.addVanBanToCollectionIfMissing(vanBanCollection, undefined, null);
        expect(expectedResult).toEqual(vanBanCollection);
      });
    });

    describe('compareVanBan', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareVanBan(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 14904 };
        const entity2 = null;

        const compareResult1 = service.compareVanBan(entity1, entity2);
        const compareResult2 = service.compareVanBan(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 14904 };
        const entity2 = { id: 29923 };

        const compareResult1 = service.compareVanBan(entity1, entity2);
        const compareResult2 = service.compareVanBan(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 14904 };
        const entity2 = { id: 14904 };

        const compareResult1 = service.compareVanBan(entity1, entity2);
        const compareResult2 = service.compareVanBan(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
