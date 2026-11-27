import { Observable, of } from 'rxjs';
import { produce } from 'immer';

import { EmpIssuanceApplicationSubmitRequestTaskPayload } from '@mrtm/api';

import { SideEffect, SubtaskOperation } from '@netz/common/forms';
import { requestTaskQuery } from '@netz/common/store';

import { EMISSIONS_SUB_TASK } from '@requests/common/components/emissions/emissions.helpers';
import { MANDATE_SUB_TASK } from '@requests/common/emp/subtasks/mandate';
import { empTaskSectionsCompletedDefaultStatusMap } from '@requests/common/emp/utils';
import { TaskItemStatus } from '@requests/common/task-item-status';
import { isNil } from '@shared/utils';

export class ListOfShipsSummarySideEffect extends SideEffect {
  subtask = EMISSIONS_SUB_TASK;
  step = undefined;
  on: SubtaskOperation[] = ['SUBMIT_SUBTASK'];

  override apply(currentPayload: EmpIssuanceApplicationSubmitRequestTaskPayload): Observable<any> {
    return of(
      produce(currentPayload, (payload) => {
        const requestTaskType = this.store.select(requestTaskQuery.selectRequestTaskType)();

        const mandateStatus =
          payload?.empSectionsCompleted[MANDATE_SUB_TASK] ??
          empTaskSectionsCompletedDefaultStatusMap?.[requestTaskType];

        if (!isNil(mandateStatus) && mandateStatus !== TaskItemStatus.IN_PROGRESS && !this.allShipsIncluded(payload)) {
          payload.empSectionsCompleted[MANDATE_SUB_TASK] = TaskItemStatus.NEEDS_REVIEW;
        }

        payload.empSectionsCompleted[this.subtask] = TaskItemStatus.COMPLETED;
      }),
    );
  }

  /**
   * Checks that every ISM ship is associated with a registered owner and that the ship details
   * stored in the mandate (IMO number and name) are still in sync with the list of ships
   */
  private allShipsIncluded(payload: EmpIssuanceApplicationSubmitRequestTaskPayload) {
    const roShips = (payload?.emissionsMonitoringPlan?.mandate?.registeredOwners ?? [])?.flatMap(
      (ro) => ro?.ships ?? [],
    );
    const ismShips = (payload?.emissionsMonitoringPlan?.emissions?.ships ?? [])?.filter(
      (ship) => ship?.details?.natureOfReportingResponsibility === 'ISM_COMPANY',
    );

    return (
      ismShips?.length === roShips?.length &&
      ismShips?.every((ismShip) =>
        roShips?.some(
          (roShip) => roShip?.imoNumber === ismShip?.details?.imoNumber && roShip?.name === ismShip?.details?.name,
        ),
      )
    );
  }
}
