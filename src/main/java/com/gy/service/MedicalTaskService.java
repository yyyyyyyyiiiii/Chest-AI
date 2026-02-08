package com.gy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gy.entity.MedicalTask;
import com.gy.model.qo.PredictQO;
import com.gy.model.vo.PredictVO;

/**
 * 诊断任务 Service 接口
 *
 * @author gy
 */
public interface MedicalTaskService extends IService<MedicalTask> {

    /**
     * 根据任务编号查询
     *
     * @param taskNo 任务编号
     * @return 诊断任务
     */
    MedicalTask getByTaskNo(String taskNo);

    /**
     * 生成唯一任务编号
     *
     * @return 任务编号
     */
    String generateTaskNo();

    /**
     * 更新任务状态
     *
     * @param id     任务ID
     * @param status 新状态
     * @return 是否成功
     */
    boolean updateStatus(Long id, String status);

    /**
     * 医生确认诊断结果
     *
     * @param id         任务ID
     * @param doctorJson 医生修正结果
     * @return 是否成功
     */
    boolean confirmDiagnosis(Long id, Object doctorJson);
    /**
     * 调用AI服务进行诊断
     */
    PredictVO diagnose(PredictQO predictQO);
}
