(function ($) {
    // 滑块验证码插件
    $.fn.sliderCaptcha = function (options) {

        if (typeof options === 'string') {
            const methodName = options;
            const args = Array.prototype.slice.call(arguments, 1);

            // 如果是 reset 方法
            if (methodName === 'reset') {
                return this.each(function() {
                    const $sliderTrack = $(this);
                    const sliderInstance = $sliderTrack.data('sliderCaptcha');
                    if (sliderInstance && typeof sliderInstance.reset === 'function') {
                        sliderInstance.reset.apply(sliderInstance, args);
                    }
                });
            }
        }

        // 默认配置
        const defaults = {
            token: null,
            successCallback: null,
            errorCallback: null
        };

        // 合并配置
        const settings = $.extend({}, defaults, options);

        // 遍历每个元素
        return this.each(function () {
            const $sliderTrack = $(this);
            const $sliderThumb = $sliderTrack.find('.slider-thumb');
            const $thumbTrack = $sliderTrack.find('.slider-track');
            const $sliderTitle = $sliderTrack.find('.slider-title');
            const $captchaInput = $sliderTrack.find('[name="captcha"]');

            const initialTitle = $sliderTitle.text();
            const initialIcon = $sliderThumb.html();
            $sliderThumb.css('touch-action', 'none');
            let pointerId = null;
            let pending = false;
            let isVerified = false;  // 添加验证状态变量
            let startX = 0;
            let endX = 0;
            let startTime = 0;
            let endTime = 0;
            let startLeft = 0;

            // 重置方法
            function reset() {
                $sliderThumb.stop(true).animate({left: 0}, 300);
                $thumbTrack.stop(true).animate({width: 0}, 300);
                $sliderTrack.removeClass('success');
                $sliderThumb.removeClass('success');
                $sliderTitle.removeClass('success');
                $sliderTitle.text(initialTitle);
                $sliderThumb.html(initialIcon);
                isVerified = false;
                $captchaInput.val('');
            }

            // 将 reset 方法暴露给元素
            $sliderTrack.data('sliderCaptcha', {
                reset: reset
            });

            function retry() {
                reset();
                if (typeof settings.errorCallback === 'function') {
                    settings.errorCallback.call($sliderTrack);
                }
            }

            $sliderThumb.on('pointerdown', function (e) {
                const pointer = e.originalEvent;
                if (isVerified || pending || pointerId !== null || pointer.button !== 0) return;
                pointerId = pointer.pointerId;
                this.setPointerCapture(pointerId);
                $sliderThumb.stop(true);
                $thumbTrack.stop(true);
                startX = pointer.clientX;
                startTime = Date.now();
                startLeft = parseFloat($sliderThumb.css('left')) || 0;
                e.preventDefault();
            });

            $sliderThumb.on('pointermove', function (e) {
                if (e.originalEvent.pointerId !== pointerId) return;

                const diffX = e.originalEvent.clientX - startX;
                const newLeft = startLeft + diffX;

                // 限制滑块移动范围
                const maxLeft = $sliderTrack.innerWidth() - $sliderThumb.outerWidth();
                const boundedLeft = Math.max(0, Math.min(newLeft, maxLeft));

                $sliderThumb.css('left', boundedLeft);
                $thumbTrack.css('width', boundedLeft);
            });

            $sliderThumb.on('pointercancel lostpointercapture', function (e) {
                if (e.originalEvent.pointerId !== pointerId) return;
                pointerId = null;
                retry();
            });

            $sliderThumb.on('pointerup', function (e) {
                if (e.originalEvent.pointerId !== pointerId) return;
                pointerId = null;
                endX = e.originalEvent.clientX;
                endTime = new Date().getTime();

                // 检查是否拖动到最右边
                const maxLeft = $sliderTrack.innerWidth() - $sliderThumb.outerWidth();
                const currentLeft = parseInt($sliderThumb.css('left')) || 0;

                // 如果拖动到最右边，验证成功
                if (currentLeft >= maxLeft - 5) { // 允许5px的误差

                    // 构建数据对象
                    const data = {
                        token: settings.token,
                        startX: startX,
                        endX: endX,
                        startTime: startTime,
                        endTime: endTime
                    };

                    pending = true;
                    $sliderTitle.text('正在验证…');
                    $.ajax({
                        url: '/auth/code/captcha',
                        type: 'POST',
                        data: JSON.stringify(data),
                        contentType: 'application/json',
                        success: function(response) {
                            pending = false;
                            if(response.code === 100000){
                                $sliderThumb.css('left', maxLeft);
                                $sliderTrack.addClass('success');
                                $sliderThumb.addClass('success');
                                $sliderTitle.addClass('success');
                                $sliderTitle.text('验证成功');
                                // 修改滑块内容为绿色对号
                                $sliderThumb.html('<img src="../static/img/chevron-success.svg" alt="">');
                                // 设置验证状态为已验证
                                isVerified = true;
                                $captchaInput.val(response.data);
                                if (typeof settings.successCallback === 'function') {
                                    settings.successCallback.call($sliderTrack, data);
                                }
                            } else {
                                retry();
                            }
                        },
                        error: function() {
                            pending = false;
                            retry();
                        }
                    });

                } else {
                    retry();
                }
            });
        });
    };
})(jQuery);
