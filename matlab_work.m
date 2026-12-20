
clc;
clear;
close all;

%% 1. 设置实验数据目录
projectDir = 'D:\IDEA_projects\optimization_kcsj';

% 根据实际文件夹名称修改
dataDir = fullfile(projectDir, 'results');

figureDir = fullfile(projectDir, 'matlab_figures');

if ~exist(dataDir, 'dir')
    error('实验数据目录不存在，请检查路径！');
end

if ~exist(figureDir, 'dir')
    mkdir(figureDir);
end

%% 2. 测试函数和算法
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

algorithms = {'RS', 'SA', 'GA'};

%% 3. 绘图
for p = 1:length(problems)

    figure('Color', 'w', 'Position', [100, 100, 1000, 650]);
    hold on;

    plotted = false;

    % 先保存数据，再统一绘制图例
    for a = 1:length(algorithms)

        fileName = [problems{p}, '_', ...
                    algorithms{a}, '_curves.csv'];

        filePath = fullfile(dataDir, fileName);

        if ~exist(filePath, 'file')
            warning('文件不存在：%s', filePath);
            continue;
        end

        %% 读取 CSV
        try
            data = readmatrix(filePath, 'NumHeaderLines', 1);
        catch
            data = dlmread(filePath, ',', 1, 0);
        end

        if size(data, 2) < 4
            warning('数据列数不足：%s', fileName);
            continue;
        end

        x = data(:, 1);
        meanValue = data(:, 2);
        minValue = data(:, 3);
        maxValue = data(:, 4);

        valid = isfinite(x) & ...
                isfinite(meanValue) & ...
                isfinite(minValue) & ...
                isfinite(maxValue);

        x = x(valid);
        meanValue = meanValue(valid);
        minValue = minValue(valid);
        maxValue = maxValue(valid);

        if isempty(x)
            continue;
        end

        %% 绘制最大值与最小值之间的阴影区域
        % 阴影不进入图例
        fill([x; flipud(x)], ...
             [minValue; flipud(maxValue)], ...
             getColor(a), ...
             'FaceAlpha', 0.16, ...
             'EdgeColor', 'none', ...
             'HandleVisibility', 'off');

        %% 绘制平均收敛曲线
        plot(x, meanValue, ...
             'Color', getColor(a), ...
             'LineWidth', 1.8, ...
             'DisplayName', algorithms{a});

        plotted = true;
    end

    %% 图形格式
    if plotted

        xlabel('Function Evaluations', ...
            'FontSize', 13, ...
            'FontName', 'Times New Roman');

        ylabel('Best-so-far Fitness', ...
            'FontSize', 13, ...
            'FontName', 'Times New Roman');

        title(['Convergence Curve - ', problems{p}], ...
            'FontSize', 15, ...
            'FontWeight', 'bold', ...
            'Interpreter', 'none');

        legend('Location', 'best', 'FontSize', 11);

        grid on;
        box on;

        xlim([1, 10000]);

        set(gca, ...
            'FontName', 'Times New Roman', ...
            'FontSize', 11, ...
            'LineWidth', 1.0);

        %% 保存图片
        pngPath = fullfile(figureDir, ...
            [problems{p}, '_convergence.png']);

        print(gcf, pngPath, '-dpng', '-r300');

        savefig(gcf, fullfile(figureDir, ...
            [problems{p}, '_convergence.fig']));

        fprintf('[完成] %s\n', problems{p});

    else
        warning('%s 没有可绘制的数据', problems{p});
    end

    close(gcf);
end

fprintf('\n全部绘图完成！图片目录：%s\n', figureDir);


%% 4. 算法颜色
function c = getColor(index)

    colors = [
        0.0000, 0.4470, 0.7410;  % RS
        0.8500, 0.3250, 0.0980;  % SA
        0.4660, 0.6740, 0.1880   % GA
    ];

    c = colors(index, :);

end
