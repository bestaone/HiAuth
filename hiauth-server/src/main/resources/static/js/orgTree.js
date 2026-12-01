(function($){

    // 定义默认选项
    const defaults = {
        tenantId: null,
        nodeOnClickCallback: function (id) {}
    };

    // 创建jQuery插件
    $.fn.devTree = function(options){

        // 合并选项
        const opt = $.extend({}, defaults, options);
        $this = $(this);

        function orgTreeNodeClick(e) {
            const $e = $(e.target);
            const pid = $e.attr("data-pid");
            $(".bd-toc nav a.active").removeClass("active");
            $e.addClass("active");
            options.nodeOnClickCallback(pid);
        }

        function buildSubNode(pe, orgs, pid){
            const ul = $("<ul></ul>");
            let hasSub = false;
            orgs.forEach(function (org) {
                if(org.pid===pid){
                    const li = $("<li><a class='rounded' href='#' data-pid='" + org.id + "'>" + org.name + "</a></li>");
                    li.click(function (e) {
                        e.stopPropagation();
                        orgTreeNodeClick(e);
                    })
                    buildSubNode(li, orgs, org.id);
                    ul.append(li);
                    hasSub = true;
                }
            });
            if(pid && hasSub){
                pe.prepend("<div class='fa fa-caret-down' aria-hidden='true'></div>");
            }
            pe.append(ul);
        }

        function orgTree() {
            $.ajax({
                type: "POST",
                url: "/" + opt.tenantId + "/orgMgr/listOrg",
                contentType: 'application/json',
                success: function (result) {
                    $this.empty();
                    buildSubNode($this, result.data, undefined);
                    console.log(result.data);
                }
            });
        }
        orgTree();
        return this;
    };

})(jQuery);
