package com.chat.app.common.utils

/**
 * 协程使用示例
 * 
 * 本文件展示项目中协程的各种使用场景，实际开发时可删除此文件。
 * 
 * 目录：
 * 1. ViewModel 中的协程使用
 * 2. Repository 中的 Flow 使用
 * 3. 协程工具扩展使用
 * 4. 并行与批量处理
 * 5. 重试与超时处理
 */

// ==========================================================
// 1. ViewModel 中的协程使用
// ==========================================================

/*
class ChatViewModel @Inject constructor(
    private val conversationRepository: ConversationRepository,
    private val messageRepository: MessageRepository,
    private val userManager: UserManager
) : BaseViewModel() {

    // ========== StateFlow 状态管理 ==========
    
    private val _conversations = MutableStateFlow<List<ConversationEntity>>(emptyList())
    val conversations: StateFlow<List<ConversationEntity>> = _conversations.asStateFlow()
    
    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()
    
    private val _chatState = MutableStateFlow<ChatState>(ChatState.Idle)
    val chatState: StateFlow<ChatState> = _chatState.asStateFlow()

    init {
        loadConversations()
        observeUnreadCount()
    }

    // ========== 方式一：launch - 基础协程启动 ==========
    
    private fun loadConversations() {
        launch {
            userManager.userId?.let { userId ->
                conversationRepository.observeConversations(userId)
                    .collect { list ->
                        _conversations.value = list
                    }
            }
        }
    }

    // ========== 方式二：launchWithLoading - 带加载状态 ==========
    
    fun refreshConversations() {
        launchWithLoading {
            val userId = userManager.userId ?: return@launchWithLoading
            val list = conversationRepository.getConversations(userId)
            _conversations.value = list
        }
    }

    // ========== 方式三：launchWithRetry - 带重试机制 ==========
    
    fun sendMessage(content: String, targetId: Long) {
        launchWithRetry(times = 3) {
            val message = createMessage(content, targetId)
            messageRepository.saveMessage(message)
            // 发送到服务器...
        }
    }

    // ========== 方式四：collectIn - 收集 Flow ==========
    
    private fun observeUnreadCount() {
        userManager.userId?.let { userId ->
            conversationRepository.observeTotalUnreadCount(userId)
                .collectIn { count ->
                    _unreadCount.value = count
                }
        }
    }

    // ========== 方式五：collectTo - 收集到 LiveData ==========
    
    private val _messages = MutableLiveData<List<MessageEntity>>()
    val messages: LiveData<List<MessageEntity>> = _messages
    
    fun observeMessages(targetId: Long) {
        userManager.userId?.let { userId ->
            messageRepository.observePrivateMessages(userId, targetId)
                .collectTo(_messages)
        }
    }

    // ========== 方式六：flowWithState - 带状态的 Flow ==========
    
    fun loadUserInfo(userId: Long) {
        flowWithState { userRepository.getUserInfo(userId) }
            .collectIn { state ->
                when (state) {
                    is FlowState.Loading -> _chatState.value = ChatState.Loading
                    is FlowState.Success -> _chatState.value = ChatState.Success(state.data)
                    is FlowState.Error -> _chatState.value = ChatState.Error(state.message)
                }
            }
    }

    // ========== 清除未读 ==========
    
    fun clearUnread(conversationId: Long) {
        launch {
            conversationRepository.clearUnread(conversationId)
        }
    }
}
*/

// ==========================================================
// 2. Repository 中的 Flow 使用
// ==========================================================

/*
class MessageRepositoryImpl @Inject constructor(
    private val messageDao: MessageDao,
    private val conversationDao: ConversationDao,
    private val userApi: UserApi
) : MessageRepository {

    // ========== 基础 Flow 观察 ==========
    
    override fun observePrivateMessages(
        currentUserId: Long, 
        targetId: Long
    ): Flow<List<MessageEntity>> {
        return messageDao.observePrivateMessages(currentUserId, targetId)
    }

    // ========== 带缓存的网络请求 Flow ==========
    
    fun getMessagesWithCache(
        currentUserId: Long,
        targetId: Long
    ): Flow<Result<List<MessageEntity>>> = flowFromNetworkAndCache(
        networkCall = { 
            userApi.getMessages(currentUserId, targetId).data 
        },
        cacheCall = { 
            messageDao.getPrivateMessages(currentUserId, targetId, 50, 0) 
        },
        saveToCache = { messages ->
            messageDao.insertAll(messages.map { it.toEntity() })
        }
    )

    // ========== 组合多个 Flow ==========
    
    fun observeConversationWithMessages(
        userId: Long,
        targetId: Long
    ): Flow<Pair<ConversationEntity?, List<MessageEntity>>> = combine(
        conversationDao.observeByTarget(userId, targetId, 1),
        messageDao.observePrivateMessages(userId, targetId)
    ) { conversation, messages ->
        Pair(conversation, messages)
    }

    // ========== 带去重的 Flow ==========
    
    fun observeUnreadCountDistinct(userId: Long): Flow<Int> {
        return conversationDao.observeTotalUnreadCount(userId)
            .distinctUntilChanged()
    }
}
*/

// ==========================================================
// 3. 协程工具扩展使用
// ==========================================================

/*
class DataSyncManager @Inject constructor(
    private val userApi: UserApi,
    private val messageRepository: MessageRepository,
    private val conversationRepository: ConversationRepository
) {

    // ========== 重试机制 ==========
    
    suspend fun syncMessages(userId: Long): Result<List<MessageEntity>> {
        return retry(times = 3, initialDelay = 1000) {
            val response = userApi.getMessages(userId)
            if (response.isSuccess()) {
                response.data
            } else {
                throw Exception(response.message)
            }
        }.let { Result.success(it) }
    }

    // ========== 超时处理 ==========
    
    suspend fun fetchWithTimeout(): TimeoutResult<UserInfo> {
        return withTimeoutOrNullResult(5000) {
            userApi.getUserInfo().data
        }
    }

    // ========== 线程切换便捷方法 ==========
    
    suspend fun processData() {
        // 在 IO 线程读取数据
        val data = withIO {
            messageRepository.getMessages()
        }
        
        // 在主线程更新 UI
        withMain {
            updateUI(data)
        }
        
        // 在默认计算线程处理
        val result = withDefault {
            data.filter { it.isRead }
        }
    }
}
*/

// ==========================================================
// 4. 并行与批量处理
// ==========================================================

/*
class ConversationManager @Inject constructor(
    private val userRepository: UserRepository,
    private val conversationRepository: ConversationRepository,
    private val messageRepository: MessageRepository
) {

    // ========== 并行执行多个请求 ==========
    
    suspend fun loadInitialData(userId: Long): InitialData {
        return parallel(
            { conversationRepository.getConversations(userId) },
            { userRepository.getUser(userId) },
            { messageRepository.getUnreadMessages(userId) }
        ) { conversations, user, unreadMessages ->
            InitialData(conversations, user, unreadMessages)
        }
    }

    // ========== 批量并行处理 ==========
    
    suspend fun markAllAsRead(conversationIds: List<Long>) {
        conversationIds.processInParallel(concurrency = 5) { id ->
            conversationRepository.clearUnread(id)
        }
    }

    // ========== 批量分批处理 ==========
    
    suspend fun syncMessages(messages: List<MessageEntity>) {
        messages.processInBatches(
            batchSize = 100,
            delayBetweenBatches = 100
        ) { batch ->
            messageRepository.saveMessages(batch)
        }
    }

    // ========== 竞速请求 ==========
    
    suspend fun fetchFromFastestServer(): MessageEntity {
        return race(
            { fetchFromServer1() },
            { fetchFromServer2() }
        )
    }
}
*/

// ==========================================================
// 5. 重试与超时处理
// ==========================================================

/*
class NetworkManager @Inject constructor(
    private val userApi: UserApi
) {

    // ========== 指数退避重试 ==========
    
    suspend fun fetchWithRetry(): UserInfo {
        return retryWithExponentialBackoff(
            times = 5,
            initialDelay = 1000,
            maxDelay = 30000
        ) {
            userApi.getUserInfo().data
        }
    }

    // ========== Flow 重试 ==========
    
    fun observeData(): Flow<Data> {
        return flow {
            emit(userApi.getData().data)
        }.retryWithExponentialBackoff(
            times = 3,
            initialDelay = 1000
        )
    }

    // ========== 节流 - 限制请求频率 ==========
    
    fun observeSearchQuery(query: String): Flow<List<UserInfo>> {
        return searchFlow(query)
            .debounce(300)  // 防抖
            .throttleFirst(1000)  // 节流
            .mapLatest { query ->
                userApi.searchUsers(query).data
            }
    }

    // ========== 超时结果处理 ==========
    
    suspend fun fetchWithTimeoutHandling(): NetworkResult<UserInfo> {
        return when (val result = withTimeoutOrNullResult(10000) {
            userApi.getUserInfo().data
        }) {
            is TimeoutResult.Success -> NetworkResult.Success(result.data)
            is TimeoutResult.Timeout -> NetworkResult.Error("请求超时")
            is TimeoutResult.Error -> NetworkResult.Error(result.throwable.message ?: "请求失败")
        }
    }
}
*/

// ==========================================================
// 6. 完整 ViewModel 示例
// ==========================================================

/*
@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val conversationRepository: ConversationRepository,
    private val messageRepository: MessageRepository,
    private val userManager: UserManager
) : BaseViewModel() {

    // 状态
    private val _uiState = MutableStateFlow<ConversationUiState>(ConversationUiState.Loading)
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()

    // 会话列表
    private val _conversations = MutableStateFlow<List<ConversationEntity>>(emptyList())
    val conversations: StateFlow<List<ConversationEntity>> = _conversations.asStateFlow()

    // 总未读数
    val unreadCount: Flow<Int> = userManager.userId
        ?.let { conversationRepository.observeTotalUnreadCount(it) }
        ?: flowOf(0)

    init {
        loadConversations()
    }

    /**
     * 加载会话列表
     */
    private fun loadConversations() {
        userManager.userId?.let { userId ->
            conversationRepository.observeConversations(userId)
                .onStart { _uiState.value = ConversationUiState.Loading }
                .catch { e -> 
                    _uiState.value = ConversationUiState.Error(e.message ?: "加载失败")
                }
                .collectIn { list ->
                    _conversations.value = list
                    _uiState.value = ConversationUiState.Success
                }
        }
    }

    /**
     * 刷新会话列表
     */
    fun refresh() {
        launchWithLoading {
            val userId = userManager.userId ?: return@launchWithLoading
            val list = conversationRepository.getConversations(userId)
            _conversations.value = list
        }
    }

    /**
     * 发送消息
     */
    fun sendMessage(content: String, targetId: Long, chatType: Int) {
        launchWithRetry(times = 3) {
            val userId = userManager.userId ?: return@launchWithRetry
            val message = MessageEntity(
                id = generateId(),
                seqId = 0,
                fromId = userId,
                toId = targetId,
                chatType = chatType,
                msgType = MessageEntity.MSG_TYPE_TEXT,
                content = content,
                extra = null,
                createTime = System.currentTimeMillis()
            )
            
            // 保存消息
            messageRepository.saveMessage(message)
            
            // 更新会话
            val conversation = conversationRepository.getConversationByTarget(
                userId, targetId, chatType
            )
            conversation?.let {
                conversationRepository.updateLastMessage(
                    it.id, message.id, content, message.createTime, message.createTime
                )
            }
        }
    }

    /**
     * 清除未读
     */
    fun clearUnread(conversationId: Long) {
        launch {
            conversationRepository.clearUnread(conversationId)
        }
    }

    /**
     * 置顶会话
     */
    fun setTop(conversationId: Long, isTop: Boolean) {
        launch {
            conversationRepository.setTop(conversationId, isTop)
        }
    }

    /**
     * 删除会话
     */
    fun deleteConversation(conversationId: Long) {
        launchWithLoading {
            conversationRepository.deleteConversation(conversationId)
        }
    }
}

// UI 状态
sealed class ConversationUiState {
    object Loading : ConversationUiState()
    object Success : ConversationUiState()
    data class Error(val message: String) : ConversationUiState()
}
*/

// ==========================================================
// 7. Compose 中使用示例
// ==========================================================

/*
@Composable
fun ConversationListScreen(
    viewModel: ConversationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadCount.collectAsState(initial = 0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("消息") },
                actions = {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge { Text(unreadCount.toString()) }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is ConversationUiState.Loading -> {
                FullScreenLoading()
            }
            is ConversationUiState.Error -> {
                ErrorContent(
                    message = (uiState as ConversationUiState.Error).message,
                    onRetry = { viewModel.refresh() }
                )
            }
            is ConversationUiState.Success -> {
                if (conversations.isEmpty()) {
                    EmptyContent(message = "暂无会话")
                } else {
                    LazyColumn(
                        modifier = Modifier.padding(padding)
                    ) {
                        items(conversations) { conversation ->
                            ConversationItem(
                                conversation = conversation,
                                onClick = { /* 跳转到聊天 */ },
                                onLongClick = { /* 显示菜单 */ }
                            )
                        }
                    }
                }
            }
        }
    }
}
*/
