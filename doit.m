
clc;
clear;
close all;

% CSV文件所在文件夹
dataFolder = fullfile(pwd, 'results');

% 10个测试函数
problems = {
    'SumSquares'
    'Rosenbrock'
    'DixonPrice'
    'Ackley'
    'Rastrigin'
    'Griewank'
    'Levy'
    'Michalewicz'
    'Schwefel'
    'StyblinskiTang'
};

% 三种算法
algorithms = {'RS', 'SA', 'GA'};

% 三种算法对应的颜色
colors = [
    0.0000, 0.4470, 0.7410;
    0.8500, 0.3250, 0.0980;
    0.4660, 0.6740, 0.1880
];

% 创建图片保存文件夹
outputFolder = fullfile(dataFolder, 'Figures');

if ~exist(outputFolder, 'dir')
    mkdir(outputFolder);
end

% 逐个测试函数绘图
for p = 1:length(problems)

    figure('Color', 'w', 'Position', [100, 100, 900, 600]);
    hold on;
    box on;
    grid on;

    for a = 1:length(algorithms)

        % CSV文件名
        fileName = sprintf('%s_%s_curves.csv', ...
            problems{p}, algorithms{a});

        filePath = fullfile(dataFolder, fileName);

        if ~isfile(filePath)
            warning('找不到文件：%s', filePath);
            continue;
        end

        % 读取数据
        data = readtable(filePath);

        x = data.evaluation;
        y = data.mean;
        yMin = data.min;
        yMax = data.max;

        % 绘制最小值和最大值范围
        fill([x; flipud(x)], ...
             [yMin; flipud(yMax)], ...
             colors(a,:), ...
             'FaceAlpha', 0.12, ...
             'EdgeColor', 'none', ...
             'HandleVisibility', 'off');

        % 绘制平均收敛曲线
        plot(x, y, ...
            'Color', colors(a,:), ...
            'LineWidth', 1.8, ...
            'DisplayName', algorithms{a});
    end

    title([problems{p}, ' Function Convergence Curves'], ...
        'FontSize', 15, 'FontWeight', 'bold');

    xlabel('Number of Function Evaluations', 'FontSize', 12);
    ylabel('Mean Best-so-far Function Value', 'FontSize', 12);

    legend('Location', 'best', 'FontSize', 11);

    set(gca, 'FontSize', 11);
    xlim([1, 10000]);

    % 保存PNG图片
    saveas(gcf, fullfile(outputFolder, ...
        [problems{p}, '_Convergence.png']));

    % 保存MATLAB图形文件，方便后续修改
    savefig(gcf, fullfile(outputFolder, ...
        [problems{p}, '_Convergence.fig']));

    hold off;
end

disp('全部收敛曲线绘制完成！');
disp(['图片保存位置：', outputFolder]);
