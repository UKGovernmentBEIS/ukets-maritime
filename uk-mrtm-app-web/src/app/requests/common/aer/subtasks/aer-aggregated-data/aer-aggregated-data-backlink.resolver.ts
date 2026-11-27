import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';

import { requestTaskQuery, RequestTaskStore } from '@netz/common/store';

import { AER_SUBTASK_NEW_ENTRY_FLOW } from '@requests/common/aer/aer.constants';
import {
  AER_AGGREGATED_DATA_PARAM,
  AerAggregatedDataWizardStep,
} from '@requests/common/aer/subtasks/aer-aggregated-data/aer-aggregated-data.helpers';
import { isNil } from '@shared/utils';

const selectShipBacklinkResolver = (returnToSummary: boolean, activatedRoute: ActivatedRouteSnapshot): string => {
  const dataId = activatedRoute.params?.[AER_AGGREGATED_DATA_PARAM];
  return returnToSummary ? '../' : !isNil(dataId) ? '../../' : '../';
};

const selectFuelConsumptionBacklinkResolver = (
  returnToSummary: boolean,
  activatedRoute: ActivatedRouteSnapshot,
  isNewEntry: boolean,
): string => {
  switch (true) {
    case returnToSummary:
      return '../';
    case isNewEntry:
      return `../${AerAggregatedDataWizardStep.SELECT_SHIP}`;
    default:
      return '../../';
  }
};

const selectAnnualEmissionsBacklinkResolver = (
  returnToSummary: boolean,
  activatedRoute: ActivatedRouteSnapshot,
): string => {
  const dataId = activatedRoute.params?.[AER_AGGREGATED_DATA_PARAM];
  return returnToSummary ? '../' : !isNil(dataId) ? `../${AerAggregatedDataWizardStep.FUEL_CONSUMPTION}` : '../';
};

const shipEmissionsSummaryBacklinkResolver = (returnToSummary: boolean, activatedRoute: ActivatedRouteSnapshot) => {
  const dataId = activatedRoute.params?.[AER_AGGREGATED_DATA_PARAM];
  return returnToSummary ? '../' : !isNil(dataId) ? `../${AerAggregatedDataWizardStep.ANNUAL_EMISSIONS}` : '../';
};

const aggregatedDataSummaryBacklinkResolver = (
  returnToSummary: boolean,
  activatedRoute: ActivatedRouteSnapshot,
  isNewEntry: boolean,
): string => {
  switch (true) {
    case isNewEntry:
      return `../../`;
    default:
      return '../';
  }
};

const stepBacklinkResolvers: Partial<
  Record<
    AerAggregatedDataWizardStep,
    (returnToSummary: boolean, activatedRoute: ActivatedRouteSnapshot, isNew: boolean) => string
  >
> = {
  [AerAggregatedDataWizardStep.SELECT_SHIP]: selectShipBacklinkResolver,
  [AerAggregatedDataWizardStep.FUEL_CONSUMPTION]: selectFuelConsumptionBacklinkResolver,
  [AerAggregatedDataWizardStep.ANNUAL_EMISSIONS]: selectAnnualEmissionsBacklinkResolver,
  [AerAggregatedDataWizardStep.SHIP_EMISSIONS]: shipEmissionsSummaryBacklinkResolver,
  [AerAggregatedDataWizardStep.AGGREGATED_DATA_SUMMARY]: aggregatedDataSummaryBacklinkResolver,
};

export const aerAggregatedDataBacklinkResolver =
  (step: AerAggregatedDataWizardStep): ResolveFn<unknown> =>
  (route: ActivatedRouteSnapshot) => {
    const store = inject(RequestTaskStore);
    const isNew = inject(AER_SUBTASK_NEW_ENTRY_FLOW, { optional: true });

    const isChange = route.queryParamMap.get('change') === 'true';
    const isEditable = store.select(requestTaskQuery.selectIsEditable)();

    const resolverFn = stepBacklinkResolvers[step];
    return resolverFn ? resolverFn(isChange || !isEditable, route, isNew) : './';
  };
