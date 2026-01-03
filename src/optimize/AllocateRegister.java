package optimize;

import midend.llvm.value.IrFunction;

public class AllocateRegister extends Optimize{

    @Override
    public void Optimize() {
        for (IrFunction irFunction : irModule.getFunctions()) {
            RegisterAllocator allocator = new RegisterAllocator(irFunction);
            //allocator.allocate(irFunction.getBlocks().get(0));
            allocator.simplyAllocate(irFunction.getBlocks().get(0));
        }
    }
}
