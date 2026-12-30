package com.ruoyi.system.service.impl;

import com.ruoyi.common.pojo.DemocraticEvaluation;
import com.ruoyi.common.pojo.Publish;
import com.ruoyi.common.pojo.PublishVO;
import com.ruoyi.common.pojo.Total;
import com.ruoyi.system.mapper.PublishMapper;
import com.ruoyi.system.mapper.TotalMapper;
import com.ruoyi.system.service.PublishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PublishServiceImpl implements PublishService {
    @Autowired
    private PublishMapper publishMapper;
    @Autowired
    private TotalMapper totalMapper;

    @Override
    public List<Publish> getAll(Publish publish) {
        return publishMapper.getAll(publish);
    }

    @Override
    public List<Publish> getAll1(Publish publish) {
        return publishMapper.getAll1(publish);
    }
    @Override
    public List<Publish> getAll2(Publish publish) {
        return publishMapper.getAll2(publish);
    }
    @Override
    public Publish getOne(Publish publish) {
        return publishMapper.getOne(publish);
    }
    @Override
    public int addPublish(Publish publish) {
        Publish publish1= publishMapper.getOne(publish);
        if (publish1 !=null){
            return 0;
        }
        int row =publishMapper.addPublish(publish);
        return row;
    }

    @Override
    public int addPublish1(Publish publish) {
        Publish publish1= publishMapper.getOne(publish);
        if (publish1 !=null){
            if (!publish.getRemark().isEmpty()) {
                publishMapper.updateRemark(publish);
            }
            Publish publish2= publishMapper.getOne1(publish);
            if (publish2!=null){
                return 0;
            }
        }else {
            publishMapper.addPublish(publish);
        }
        Publish one = publishMapper.getOne(publish);
        publish.setRnId(one.getId());
        publishMapper.addPublishs(publish);
        return 1;
    }

    @Override
    public List<PublishVO> getexport(Publish publish) {
        return publishMapper.getexport(publish);
    }

    @Override
    public void handleAdd(Integer id) {
        publishMapper.handleAdd(id);
    }

    @Override
    public Publish getone(Integer id) {
        return publishMapper.getone(id);
    }

    @Override
    public void handleDelete(Integer id) {
        publishMapper.handleDelete(id);
    }

    @Override
    public void sets(Integer id) {
        publishMapper.sets(id);
    }

    @Override
    public int checkExcellenceRate(Integer id, Integer voterId) {
        int count = publishMapper.countMyDE(id, voterId);
        int countExcellence = publishMapper.countMyExcellenceDE(id, voterId);
        if ((countExcellence + 1) * 2 > count) {
            return 1;
        }
        return 0;
    }

    @Override
    public int getExcellenceRate(Integer id, Integer voterId) {
        return publishMapper.countMyExcellenceDE(id, voterId);
    }

    @Override
    public int getExcellenceRate1(Integer id, Integer voterId) {
        return publishMapper.countMyExcellenceDE1(id, voterId);
    }

    @Override
    public List<DemocraticEvaluation> getDemoList(DemocraticEvaluation democraticEvaluation) {
        return publishMapper.getDemoList(democraticEvaluation);
    }
    @Override
    public DemocraticEvaluation getOneDemo(DemocraticEvaluation democraticEvaluation) {
        return publishMapper.getOneDemo(democraticEvaluation);
    }
    @Override
    public void deletePublic(Integer[] ids) {
        for (Integer id : ids) {
            List<Map<String, Object>> affected =
                    publishMapper.listToRecalculate(id);
            String yearQuarter = publishMapper.getPublishbyid(id);
            publishMapper.deletePublic(id);
            int rowAll  = publishMapper.deleteAll(id);   // 返回受影响行数
            int rowAll1 = publishMapper.deleteAll1(id);  // 返回受影响行数
            if (rowAll > 0) {
                /* 3. 对每一个被波及的人重算总分 -------------------- */
                for (Map<String, Object> m : affected) {
                    Integer userId      = (Integer) m.get("userId");
                    // 复用下面抽出来的方法
                    recalculateTotal(userId, yearQuarter);
                }
            } else if (rowAll1 > 0) {
                publishMapper.deleteScore(id,yearQuarter);
            }
        }
    }
    /**
     * 重算某员工某季度总分（身份加权逻辑同 submitEvaluation1）
     */
    private void recalculateTotal(Integer userId, String yearQuarter) {
        List<Publish> list = publishMapper.getPublish(userId, yearQuarter);
        if (list == null || list.isEmpty()) {
            // 删光了，直接清 0
            Total t = totalMapper.selectById(userId, yearQuarter);
            if (t != null) {
                t.setQuiltScore(0.0);
                publishMapper.updateTotal1(t);
            }
            return;
        }
        // 下面完全拷贝你 submitEvaluation1 里的加权逻辑
        boolean hasType1 = false, hasType2 = false, hasType3 = false, hasType5 = false;
        int countType4 = 0;
        double s1 = 0, s2 = 0, s3 = 0, s4 = 0, s5 = 0;
        for (Publish p : list) {
            switch (p.getIdentityType()) {
                case 1: hasType1 = true; s1 = p.getScore(); break;
                case 2: hasType2 = true; s2 = p.getScore(); break;
                case 3: hasType3 = true; s3 = p.getScore(); break;
                case 5: hasType5 = true; s5 = p.getScore(); break;
                case 4: countType4++; s4 += p.getScore(); break;
            }
        }
        double totalScore = 0;
        if (hasType1) {
            totalScore = s1 * 0.6;
            if (hasType3 && countType4 > 0) {
                totalScore += s3 * 0.2 + (s4 / countType4) * 0.2;
            } else if (hasType3) {
                totalScore += s3 * 0.4;
            } else if (countType4 > 0) {
                totalScore += (s4 / countType4) * 0.4;
            }
        } else if (hasType2 && hasType5) {
            totalScore = s5 * 0.6 + s2 * 0.4;
        } else {
            // 平分
            double sum = list.stream().mapToDouble(Publish::getScore).sum();
            totalScore = sum / list.size();
        }
        // 落库
        Total t = totalMapper.selectById(userId, yearQuarter);
        if (t == null) {
            t = new Total();
            t.setEmployeeId(userId);
            t.setYearQuarter(yearQuarter);
        }
        t.setQuiltScore(totalScore);
        if (t.getId() != null) {
            publishMapper.updateTotal1(t);
        } else {
            totalMapper.insertTotal(t);
        }
    }
    @Override
    public List<Publish> getDE(Publish publish) {
        return publishMapper.getDE(publish);
    }
    @Override
    public int submitEvaluation(Integer id, Integer userId, Integer voterId, Integer evaluationRating) {
        DemocraticEvaluation democraticEvaluation = publishMapper.getOneDE(id, userId,voterId);
        Publish publish = new Publish();
        publish.setId(id);
        Publish one = publishMapper.getOne(publish);
        one.setUserId(userId);
        List<Integer> role = publishMapper.getRole(voterId);
        int scoreToAdd;
        int kind;
        int people =publishMapper.getp();
        int good =  publishMapper.getg(id, voterId);
        // 根据评价等级和是否有105角色来设置得分
        if (role != null && role.contains(105)) {
            kind = 1;
            if (evaluationRating == 4) {
                if (good>=people/2){
                    return 0;
                }
                scoreToAdd = 20;
            } else if (evaluationRating == 3) {
                scoreToAdd = 18;
            } else if (evaluationRating == 2) {
                scoreToAdd = 16;
            } else if (evaluationRating == 1) {
                scoreToAdd = 14;
            } else {
                // 处理无效的 evaluationRating 值
                scoreToAdd = 0; // 或抛出异常，具体取决于业务需求
            }
        } else {
            kind=2;
            if (evaluationRating == 4) {
                if (good>=people/2){
                    return 0;
                }
                scoreToAdd = 10;
            } else if (evaluationRating == 3) {
                scoreToAdd = 8;
            } else if (evaluationRating == 2) {
                scoreToAdd = 6;
            } else if (evaluationRating == 1) {
                scoreToAdd = 4;
            } else {
                // 处理无效的 evaluationRating 值
                scoreToAdd = 0; // 或抛出异常，具体取决于业务需求
            }
        }
        if (democraticEvaluation != null) {
            // 如果存在记录，直接更新
            publishMapper.updataOneDE(id, userId, voterId, scoreToAdd,kind);
            // 更新后重新计算总分和平均分
            Integer count = publishMapper.getCount(id, userId);
            Integer count1 = publishMapper.getCount1(id, userId);
            Integer getAllS = publishMapper.getAllS(id,userId);
            Integer getAllS1 = publishMapper.getAllS1(id,userId);
            Double newTotalScore = getAllS != null  ? (double)getAllS/count : 0.0;
            Double newTotalScore1 = getAllS1 != null ? (double)getAllS1/count1 : 0.0;
            Double averageScore = newTotalScore + newTotalScore1;
            one.setScores(averageScore);
            publishMapper.updateTotal(one);
            return 1;
        }
        Total total =totalMapper.selectById(userId,one.getYearQuarter());
        Integer getAllS = publishMapper.getAllS(id,userId); // 获取当前总分，确保类型为 Double
        getAllS = (getAllS == null ? 0 : getAllS);
        Integer getAllS1 = publishMapper.getAllS1(id,userId); // 获取当前总分，确保类型为 Double
        getAllS1 = (getAllS1 == null ? 0 : getAllS1);
        Integer count = publishMapper.getCount(id, userId);
        Integer count1 = publishMapper.getCount1(id, userId);
        if (total != null) {
            if (kind == 1){
                getAllS += scoreToAdd;
                count ++;
            }else {
                getAllS1 += scoreToAdd;
                count1 ++;
            }
            Double newTotalScore = getAllS != null && count !=0 ? (double)getAllS/count : 0.0;
            Double newTotalScore1 = getAllS1 != null && count1 !=0 ? (double)getAllS1/count1 : 0.0;
            Double averageScore = newTotalScore + newTotalScore1;
            one.setScores(averageScore);
            // 假设存在 averageScore 字段
            publishMapper.updateTotal(one);
        } else {
            if (kind == 1){
                getAllS += scoreToAdd;
            }else {
                getAllS1 += scoreToAdd;
            }
            Double newTotalScore = getAllS != null ? getAllS/1 : 0.0;
            Double newTotalScore1 = getAllS1 != null ? getAllS1/1 : 0.0;
            Double averageScore = newTotalScore + newTotalScore1;
            one.setScores(averageScore); // 假设存在 averageScore 字段
            publishMapper.insertTotal(one); // 插入新的记录
        }
        return publishMapper.submitEvaluation(id, userId, voterId, scoreToAdd,kind);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submitEvaluation1(Integer rnId, Integer userId, Integer leaderId, Double evaluationRating) {
        // 参数验证
        if (rnId == null || userId == null || leaderId == null || evaluationRating == null) {
            throw new IllegalArgumentException("参数不能为空：rnId, userId, leaderId, evaluationRating 均为必填参数");
        }

        try {
            // 1. 更新领导评价分数（数据库操作1）
            publishMapper.updataOneLE(rnId, userId, leaderId, evaluationRating);
            // 2. 查询当前员工的季度信息
            Publish publish1 = new Publish();
            publish1.setEmployeeId(userId);
            publish1.setRnId(rnId);
            Publish one1 = publishMapper.getOne1(publish1);

            // 检查 one1 是否为 null，避免后续 NullPointerException
            if (one1 == null) {
                throw new IllegalArgumentException("未找到对应的季度信息");
            }

            String yearQuarter = one1.getYearQuarter();
            if (yearQuarter == null || yearQuarter.isEmpty()) {
                throw new IllegalArgumentException("季度信息不能为空");
            }

            // 3. 查询该员工当前季度的所有评价记录
            List<Publish> publish = publishMapper.getPublish(userId, yearQuarter);
            if (publish == null) {
                publish = new ArrayList<>();
            }

            // 4. 计算当前 rnId 下的优秀比例（小数格式，如 0.3、0.5）
            Double mygood = publishMapper.getmygood(rnId);
            // 处理边界情况：mygood 为 null（无数据时），默认按 0 处理
            double excellentRatio = mygood != null ? mygood.doubleValue() : 0.0;
            // 5. 核心校验：优秀比例 > 0.5 时，触发回滚并提示
            if (excellentRatio > 0.5) {
                // 手动触发事务回滚（确保即使后续无异常也回滚）
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                throw new IllegalArgumentException("已超过 50% 上限，评价提交失败！");
            }
            // 6. 原有评分计算逻辑（保持不变）
            double currentScore = 0;
            boolean hasType1 = false, hasType3 = false, hasType2 = false, hasType5 = false;
            int countType4 = 0;
            double scoreType1 = 0, scoreType2 = 0, scoreType3 = 0, scoreType4 = 0, scoreType5 = 0;
            for (Publish p : publish) {
                if (p != null && p.getIdentityType() != null) { // 添加空值检查
                    if (p.getIdentityType() == 1) {
                        hasType1 = true;
                        scoreType1 = p.getScore() != null ? p.getScore() : 0;
                    } else if (p.getIdentityType() == 2) {
                        hasType2 = true;
                        scoreType2 = p.getScore() != null ? p.getScore() : 0;
                    } else if (p.getIdentityType() == 3) {
                        hasType3 = true;
                        scoreType3 = p.getScore() != null ? p.getScore() : 0;
                    } else if (p.getIdentityType() == 5) {
                        hasType5 = true;
                        scoreType5 = p.getScore() != null ? p.getScore() : 0;
                    } else if (p.getIdentityType() == 4) {
                        countType4++;
                        scoreType4 += p.getScore() != null ? p.getScore() : 0;
                    }
                }
            }
            if (hasType1) {
                currentScore = scoreType1 * 0.6;
                if (hasType3 && countType4 > 0) {
                    currentScore += scoreType3 * 0.2;
                    double scorePerType4 = 0.2 / countType4;
                    currentScore += scorePerType4 * scoreType4;
                } else if (hasType3) {
                    currentScore += scoreType3 * 0.4;
                } else if (countType4 > 0) {
                    double scorePerType4 = 0.4 / countType4;
                    currentScore += scorePerType4 * countType4;
                }
            } else if (hasType2 && hasType5) {
                currentScore = scoreType5 * 0.6 + scoreType2 * 0.4;
            } else {
                int totalMembers = publish.size();
                if (totalMembers > 0) {
                    double totalScore = publish.stream()
                            .filter(p -> p != null && p.getScore() != null) // 过滤空值
                            .mapToDouble(Publish::getScore).sum();
                    currentScore = totalScore / totalMembers;
                } else {
                    currentScore = 0;
                }
            }
            // 确保分数有效
            if (Double.isInfinite(currentScore) || Double.isNaN(currentScore)) {
                currentScore = 0.0;
            }
            // 7. 保存总分到数据库（数据库操作2）
            Total total = totalMapper.selectById(userId, yearQuarter);
            if (total != null) {
                total.setQuiltScore(currentScore);
                publishMapper.updateTotal1(total);
            } else {
                total = new Total();
                total.setEmployeeId(userId);
                total.setYearQuarter(yearQuarter);
                total.setQuiltScore(currentScore);
                publishMapper.insertTotal1(total);
            }
            return 1; // 成功返回
        } catch (IllegalArgumentException e) {
            // 业务异常直接抛出，触发回滚（@Transactional 会处理）
            throw e;
        } catch (Exception e) {
            // 其他异常（如数据库异常），回滚并包装为业务异常
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            String errorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            throw new IllegalArgumentException("评价提交失败：" + errorMessage, e);
        }
    }
    @Override
    public List<DemocraticEvaluation> getmyDE(DemocraticEvaluation democraticEvaluation) {
        return publishMapper.getmyDE(democraticEvaluation);
    }
    @Override
    public List<DemocraticEvaluation> getallpublish(DemocraticEvaluation democraticEvaluation) {
        String year = publishMapper.getre(democraticEvaluation.getRnId());
        democraticEvaluation.setYearQuarter(year);
        return publishMapper.getallpublish(democraticEvaluation);
    }
    @Override
    public List<Publish> getmyLe(Publish publish) {
        return publishMapper.getmyLe(publish);
    }
}