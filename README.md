## 服务架构图

下方为参考你提供的示意图整理的 Mermaid 服务架构图。源文件见 `architecture.mmd`，可直接在支持 Mermaid 的工具中渲染与修改。

```mermaid
flowchart LR
  %% External
  ext[麻雀]

  %% 名单服务
  subgraph NS[名单服务]
    direction LR

    subgraph Ingest[入库]
      direction TB
      crash[撞库]
      blacklist[黑名单]
      calllimit[呼叫限制]
      postproc[后置处理]
    end

    subgraph Result[结果]
      direction TB
      delay[延期]
      event[事件]
    end
  end

  %% Queues / Topics
  q_in[(入库消息)]
  q_split[(拆分消息)]
  q_close1[(结案消息)]
  q_close2[(结案消息)]

  %% Other Services
  report[报表服务]
  sms[短信服务]
  dispatch[分配服务]
  human[人工服务]
  ai[AI服务]

  %% Flows
  ext -- 名单下发 --> Ingest
  NS -- 拨控 --> report
  NS -- 拨控 --> sms

  Ingest --> q_in
  NS -- 生产拆分消息 --> q_split
  q_split -- 消费拆分消息 --> dispatch

  Result --> q_close1
  NS -- 生产/消费 结案消息 --> q_close2

  q_close1 --> human
  q_close1 --> ai

  q_close2 --> human
  q_close2 --> ai
```

- 如需调整节点或连线，直接编辑 `architecture.mmd` 并将内容粘贴到此处即可。
