package tw.edu.pu.csim.tcyang.mole

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import tw.edu.pu.csim.tcyang.mole.ui.theme.MoleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoleTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MoleScreen()
                }
            }
        }
    }
}

@Composable
fun MoleScreen(
    // viewModel() 函數會自動處理 ViewModel 的創建和生命週期管理。
    // 如果 ViewModel 已經存在（例如在螢幕旋轉後），它會返回現有的實例。
    moleViewModel: MoleViewModel = viewModel(),
    owlViewModel: OwlViewModel = viewModel()
) {
    val counter = moleViewModel.counter

    val stay = moleViewModel.stay

    // DP-to-pixel轉換
    val density = LocalDensity.current

    // 地鼠Dp轉Px
    val moleSizeDp = 150.dp
    val moleSizePx = with(density) { moleSizeDp.roundToPx() }



    Box(
        modifier = Modifier.fillMaxSize()
            .onSizeChanged { intSize ->  // 用來獲取全螢幕尺寸px
                moleViewModel.getArea(intSize, moleSizePx) },
        Alignment.Center
    ) {
        Text("分數: $counter \n時間: $stay")
    }

    Image(
        painter = painterResource(id = R.drawable.mole),
        contentDescription = "地鼠",
        modifier = Modifier
            .offset { IntOffset(moleViewModel.offsetX, moleViewModel.offsetY) }
            .size(moleSizeDp)
            .clickable { moleViewModel.incrementCounter()  }
    )

    // 從 OwlViewModel 觀察貓頭鷹的位置
    val owlOffsetX = owlViewModel.owlOffsetX
    val owlOffsetY = owlViewModel.owlOffsetY


    Image(
        painter = painterResource(id = R.drawable.owl),
        contentDescription = "貓頭鷹",
        modifier = Modifier
            .offset { IntOffset(owlOffsetX,owlOffsetY) }
            .size(moleSizeDp/2)
            // 透過 pointerInput 處理手勢
            .pointerInput(Unit) {
                // 拖曳事件發生時，更新偏移量
                detectDragGestures { change, dragAmount ->
                    // 消耗事件，表示已處理，不需再傳遞給其他處理器
                    change.consume()
                    // 將拖曳更新的任務委託給 OwlViewModel
                    owlViewModel.owlDrag(dragAmount.x.toInt(),
                        dragAmount.y.toInt())
                }
            }
    )




}
