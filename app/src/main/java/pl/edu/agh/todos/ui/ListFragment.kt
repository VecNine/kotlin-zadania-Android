package pl.edu.agh.todos.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import pl.edu.agh.todos.MyApp
import pl.edu.agh.todos.R
import pl.edu.agh.todos.databinding.FragmentListBinding

/**
 * Fragment listy zadań łączący styl Demo_3 (Fragment + RecyclerView) z zasadami Wykładu 3:
 * ViewBinding we Fragmencie oraz bezpieczną obserwacją StateFlow przez repeatOnLifecycle (Skrypt 2, Slajd 18).
 */
class ListFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TodosViewModel by viewModels {
        val container = (requireActivity().application as MyApp).appContainer
        TodosViewModel.Factory(container.repository, container.workManager)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvAdapter = RvAdapter()
        binding.lvTodoList.adapter = rvAdapter
        binding.lvTodoList.layoutManager = LinearLayoutManager(requireContext())

        binding.btnRefresh.setOnClickListener {
            viewModel.refreshNow()
        }
        binding.btnSync.setOnClickListener {
            viewModel.enqueueBackgroundSync()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state, rvAdapter)
                }
            }
        }
    }

    private fun renderState(state: TodosUiState, rvAdapter: RvAdapter) {
        rvAdapter.submitList(state.items)
        binding.progressBar.isVisible = state.isRefreshing
        binding.tvWorkStatus.text = getString(R.string.status_prefix, state.workStatusText)

        if (state.isRefreshing) {
            binding.tvEmptyState.text = getString(R.string.empty_list_message)
        }

        val showEmpty = state.items.isEmpty() && !state.isRefreshing
        binding.tvEmptyState.isVisible = showEmpty

        val errorMessage = state.refreshError
        if (errorMessage != null) {
            if (showEmpty) {
                binding.tvEmptyState.text = errorMessage
            }
            Snackbar.make(binding.root, errorMessage, Snackbar.LENGTH_SHORT).show()
            viewModel.onErrorConsumed()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
